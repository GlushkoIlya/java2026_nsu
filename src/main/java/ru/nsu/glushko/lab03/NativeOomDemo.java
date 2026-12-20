package ru.nsu.glushko.lab03;

/** Deliberately exhausts native process memory; run only in a memory-limited container. */
public final class NativeOomDemo {
    private NativeOomDemo() {}
    public static void main(String[] args) {
        System.err.println("About to exhaust native memory. Stop this process only in an isolated container.");
        NativeOps.dangerousAllocate();
    }
}
