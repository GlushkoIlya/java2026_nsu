package ru.nsu.glushko.lab07;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.LoaderClassPath;
import java.io.ByteArrayInputStream;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;

public final class TracingAgent {
    private TracingAgent() {}

    public static void premain(String args, Instrumentation instrumentation) { install(instrumentation); }
    public static void agentmain(String args, Instrumentation instrumentation) { install(instrumentation); }

    private static void install(Instrumentation instrumentation) {
        instrumentation.addTransformer(new TraceTransformer(), true);
        System.out.println("TracingAgent installed");
    }

    static final class TraceTransformer implements ClassFileTransformer {
        @Override
        public byte[] transform(Module module, ClassLoader loader, String className,
                                Class<?> classBeingRedefined, ProtectionDomain domain,
                                byte[] bytecode) throws IllegalClassFormatException {
            if (className == null || !className.startsWith("ru/nsu/glushko/lab07/")
                    || className.endsWith("TracingAgent") || className.endsWith("Trace"))
                return null;

            ClassPool pool = new ClassPool(true);
            if (loader != null) pool.insertClassPath(new LoaderClassPath(loader));
            CtClass type = null;
            try {
                type = pool.makeClass(new ByteArrayInputStream(bytecode));
                boolean changed = false;
                for (CtMethod method : type.getDeclaredMethods()) {
                    if (!method.hasAnnotation(Trace.class)) continue;
                    String methodName = method.getName();
                    method.addLocalVariable("__traceStart", CtClass.longType);
                    method.insertBefore("{ __traceStart = System.nanoTime(); "
                            + "System.out.println(\"ENTER " + methodName + "\"); }");
                    // finally=true logs both normal and exceptional exits without changing semantics.
                    method.insertAfter("{ System.out.println(\"EXIT " + methodName
                            + " ns=\" + (System.nanoTime() - __traceStart)); }", true);
                    changed = true;
                }
                return changed ? type.toBytecode() : null;
            } catch (Exception exception) {
                IllegalClassFormatException failure =
                        new IllegalClassFormatException("Cannot instrument " + className + ": " + exception);
                failure.initCause(exception);
                throw failure;
            } finally {
                if (type != null) type.detach();
            }
        }
    }
}
