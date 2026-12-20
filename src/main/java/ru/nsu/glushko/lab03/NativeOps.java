package ru.nsu.glushko.lab03;

public final class NativeOps {
    static {
        System.loadLibrary("lab03");
    }

    private NativeOps() {}

    public static native long allocate1Kb();
    public static native void freeMemory(long address);
    /** Returns String.length(): the number of UTF-16 code units. */
    public static native int stringLength(String value);
    public static native void updateBean(Bean bean, int number);
    public static native long createBox(long value);
    public static native long readBox(long address);
    public static native void freeBox(long address);
    public static native void dangerousAllocate();

    public static class Bean {
        public int number;
        public String text = "JNI";
        public Bean child;
        public int[] ints = {1, 2};
        public Bean[] beans;
    }
}
