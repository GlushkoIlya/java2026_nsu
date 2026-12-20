package ru.nsu.glushko.lab01;

import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.GraphLayout;
import org.openjdk.jol.vm.VM;

/** Empirical object-layout measurements for the heap lab; values depend on the executing JVM. */
public final class ObjectLayoutExperiment {
    private ObjectLayoutExperiment() {}

    static final class EmptyPayload {}

    static final class PrimitivePayload {
        boolean flag;
        byte byteValue;
        short shortValue;
        char charValue;
        int intValue;
        float floatValue;
        long longValue;
        double doubleValue;
    }

    static final class ReferencePayload {
        Object reference;
    }

    static final class ArrayPayload {
        byte[] bytes = new byte[128];
        int[] numbers = new int[32];
        String label = "payload-string";
        Object[] references = {new Object(), "nested"};
    }

    public static void main(String[] args) {
        System.out.println("=== VM layout details ===");
        System.out.println(VM.current().details());
        printLayout("empty object", new EmptyPayload());
        printLayout("primitive fields", new PrimitivePayload());
        printLayout("single reference field", new ReferencePayload());
        ArrayPayload graph = new ArrayPayload();
        printLayout("arrays and String references", graph);
        System.out.println("=== Reachable object graph footprint ===");
        System.out.println(GraphLayout.parseInstance(graph).toFootprint());
        System.out.println("=== Reachable object graph details ===");
        System.out.println(GraphLayout.parseInstance(graph).toPrintable());
    }

    private static void printLayout(String label, Object instance) {
        System.out.println("=== " + label + " ===");
        System.out.println(ClassLayout.parseInstance(instance).toPrintable());
        System.out.println("shallowInstanceSize=" + ClassLayout.parseInstance(instance).instanceSize() + " bytes");
    }
}
