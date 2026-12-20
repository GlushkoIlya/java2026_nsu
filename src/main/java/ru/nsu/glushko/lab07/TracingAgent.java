package ru.nsu.glushko.lab07;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.CtNewMethod;
import javassist.LoaderClassPath;
import javassist.Modifier;
import javassist.bytecode.AnnotationsAttribute;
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

    /** Re-throws the same Throwable without changing the instrumented method's declared signature. */
    @SuppressWarnings("unchecked")
    public static RuntimeException unchecked(Throwable failure) {
        TracingAgent.<RuntimeException>throwAny(failure);
        return new RuntimeException("unreachable");
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void throwAny(Throwable failure) throws T {
        throw (T) failure;
    }

    static final class TraceTransformer implements ClassFileTransformer {
        @Override
        public byte[] transform(Module module, ClassLoader loader, String className,
                                Class<?> classBeingRedefined, ProtectionDomain domain,
                                byte[] bytecode) throws IllegalClassFormatException {
            if (className == null || !className.startsWith("ru/nsu/glushko/lab07/")
                    || className.endsWith("TracingAgent") || className.endsWith("Trace")) return null;

            ClassPool pool = new ClassPool(true);
            if (loader != null) pool.insertClassPath(new LoaderClassPath(loader));
            CtClass type = null;
            try {
                type = pool.makeClass(new ByteArrayInputStream(bytecode));
                for (CtMethod existing : type.getDeclaredMethods()) {
                    if (existing.getName().contains("$trace$impl")) return null;
                }

                boolean changed = false;
                for (CtMethod method : type.getDeclaredMethods()) {
                    AnnotationsAttribute annotations = (AnnotationsAttribute)
                            method.getMethodInfo().getAttribute(AnnotationsAttribute.visibleTag);
                    if (annotations == null || annotations.getAnnotation(Trace.class.getName()) == null
                            || Modifier.isNative(method.getModifiers())
                            || Modifier.isAbstract(method.getModifiers())) continue;

                    String originalName = method.getName();
                    String implementationName = originalName + "$trace$impl";
                    CtMethod wrapper = CtNewMethod.copy(method, originalName, type, null);
                    method.setName(implementationName);
                    wrapper.setBody(wrapperBody(type, originalName, implementationName, wrapper));
                    type.addMethod(wrapper);
                    System.out.println("TracingAgent transformed " + className + "#" + originalName);
                    changed = true;
                }
                return changed ? type.toBytecode() : null;
            } catch (Exception exception) {
                System.err.println("TracingAgent failed to transform " + className);
                exception.printStackTrace(System.err);
                IllegalClassFormatException failure =
                        new IllegalClassFormatException("Cannot instrument " + className + ": " + exception);
                failure.initCause(exception);
                throw failure;
            } finally {
                if (type != null) type.detach();
            }
        }

        private static String wrapperBody(CtClass owner, String methodName,
                                          String implementationName, CtMethod wrapper) throws Exception {
            boolean isStatic = Modifier.isStatic(wrapper.getModifiers());
            boolean returnsVoid = wrapper.getReturnType() == CtClass.voidType;
            String invocation = (isStatic ? owner.getName() : "this") + "."
                    + implementationName + "($$)";
            String invokeAndReturn = returnsVoid ? invocation + "; return;" : "return " + invocation + ";";
            return "{ long __traceStart = System.nanoTime(); int __traceAttempt = 0;"
                    + " System.out.println(\"ENTER " + methodName + " args=\" + java.util.Arrays.deepToString($args));"
                    + " try { while (true) { try { " + invokeAndReturn + " }"
                    + " catch (java.lang.Throwable __traceFailure) {"
                    + "   __traceAttempt++;"
                    + "   if (__traceAttempt < 3) { System.out.println(\"RETRY " + methodName
                    + " attempt=\" + __traceAttempt); continue; }"
                    + "   throw ru.nsu.glushko.lab07.TracingAgent.unchecked(__traceFailure);"
                    + " } } } finally {"
                    + " System.out.println(\"EXIT " + methodName + " args=\" + java.util.Arrays.deepToString($args)"
                    + " + \" elapsedNs=\" + (System.nanoTime() - __traceStart)); } }";
        }
    }
}
