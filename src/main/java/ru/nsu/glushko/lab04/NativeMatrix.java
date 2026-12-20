package ru.nsu.glushko.lab04;

public final class NativeMatrix {
    static { System.loadLibrary("lab04"); }
    private NativeMatrix() {}

    public static native double[] multiply(double[] left, double[] right, int size);
}
