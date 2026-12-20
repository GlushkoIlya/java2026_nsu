package ru.nsu.glushko.lab03;

/** Deliberately crashes this JVM process in a native call chain; run only in a disposable process. */
public final class NativeCrashDemo {
    private NativeCrashDemo() {}
    public static void main(String[] args) {
        System.err.println("About to trigger a controlled native crash in an isolated JVM.");
        NativeOps.nativeCrashDemo();
    }
}
