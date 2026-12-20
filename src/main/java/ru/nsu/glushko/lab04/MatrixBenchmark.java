package ru.nsu.glushko.lab04;

import java.util.Arrays;
import java.util.Random;

public final class MatrixBenchmark {
    private MatrixBenchmark() {}

    static double[] multiplyJava(double[] a, double[] b, int n) {
        if (a == null || b == null || n <= 0 || (long)n * n != a.length || a.length != b.length)
            throw new IllegalArgumentException("Matrices must be square and have n*n elements");
        double[] result = new double[a.length];
        for (int i = 0; i < n; i++)
            for (int k = 0; k < n; k++) {
                double factor = a[i * n + k];
                for (int j = 0; j < n; j++) result[i * n + j] += factor * b[k * n + j];
            }
        return result;
    }

    private static long median(long[] values) {
        long[] copy = values.clone();
        Arrays.sort(copy);
        return copy[copy.length / 2];
    }

    public static void main(String[] args) {
        for (int n : new int[]{128, 256}) {
            Random random = new Random(7);
            double[] a = new double[n * n], b = new double[n * n];
            for (int i = 0; i < a.length; i++) { a[i] = random.nextDouble(); b[i] = random.nextDouble(); }

            for (int i = 0; i < 3; i++) {
                multiplyJava(a, b, n);
                NativeMatrix.multiply(a, b, n);
            }
            long[] javaTimes = new long[7], nativeTimes = new long[7];
            for (int i = 0; i < javaTimes.length; i++) {
                long start = System.nanoTime();
                double[] javaResult = multiplyJava(a, b, n);
                javaTimes[i] = System.nanoTime() - start;

                start = System.nanoTime();
                double[] nativeResult = NativeMatrix.multiply(a, b, n);
                nativeTimes[i] = System.nanoTime() - start;
                if (nativeResult == null || javaResult.length != nativeResult.length)
                    throw new AssertionError("Native multiplication returned invalid result");
                for (int j = 0; j < javaResult.length; j++)
                    if (Math.abs(javaResult[j] - nativeResult[j]) > 1e-8)
                        throw new AssertionError("Mismatch at index " + j);
            }
            System.out.printf("n=%d Java median=%.3f ms; C median=%.3f ms%n",
                n, median(javaTimes) / 1e6, median(nativeTimes) / 1e6);
        }
    }
}
