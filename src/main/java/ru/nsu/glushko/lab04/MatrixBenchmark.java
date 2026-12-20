package ru.nsu.glushko.lab04;

import java.util.Arrays;
import java.util.Random;

public final class MatrixBenchmark {
    private MatrixBenchmark() {}

    private static final class Matrix {
        final int size;
        final double[] values;
        Matrix(int size) {
            this.size = size;
            this.values = new double[size * size];
        }
    }

    static double[] multiplyJava(double[] left, double[] right, int n) {
        if (left == null || right == null || n <= 0
                || (long) n * n != left.length || left.length != right.length) {
            throw new IllegalArgumentException("Matrices must be square and have n*n elements");
        }
        Matrix a = new Matrix(n);
        Matrix b = new Matrix(n);
        System.arraycopy(left, 0, a.values, 0, left.length);
        System.arraycopy(right, 0, b.values, 0, right.length);
        return multiplyJava(a, b).values;
    }

    static Matrix multiplyJava(Matrix left, Matrix right) {
        validate(left, right);
        Matrix result = new Matrix(left.size);
        int n = left.size;
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < n; k++) {
                double factor = left.values[i * n + k];
                for (int j = 0; j < n; j++) {
                    result.values[i * n + j] += factor * right.values[k * n + j];
                }
            }
        }
        return result;
    }

    private static void validate(Matrix left, Matrix right) {
        if (left == null || right == null || left.size <= 0 || left.size != right.size
                || left.values.length != right.values.length) {
            throw new IllegalArgumentException("Matrices must be non-null square matrices of equal size");
        }
    }

    private static long median(long[] values) {
        long[] copy = values.clone();
        Arrays.sort(copy);
        return copy[copy.length / 2];
    }

    private static Matrix randomMatrix(int n, Random random) {
        Matrix matrix = new Matrix(n);
        for (int i = 0; i < matrix.values.length; i++) matrix.values[i] = random.nextDouble(-1.0, 1.0);
        return matrix;
    }

    public static void main(String[] args) {
        String sizesOption = "128,1024";
        int repetitions = 3;
        for (String arg : args) {
            if (arg.startsWith("--sizes=")) sizesOption = arg.substring("--sizes=".length());
            else if (arg.startsWith("--repeats=")) repetitions = Integer.parseInt(arg.substring("--repeats=".length()));
            else throw new IllegalArgumentException("Unknown option: " + arg);
        }
        if (repetitions <= 0) throw new IllegalArgumentException("--repeats must be positive");

        for (String sizeText : sizesOption.split(",")) {
            int n = Integer.parseInt(sizeText.trim());
            Random random = new Random(2026L + n);
            Matrix a = randomMatrix(n, random);
            Matrix b = randomMatrix(n, random);

            multiplyJava(a, b);
            NativeMatrix.multiply(a.values, b.values, n);

            long[] javaTimes = new long[repetitions];
            long[] nativeTimes = new long[repetitions];
            for (int i = 0; i < repetitions; i++) {
                long start = System.nanoTime();
                Matrix javaResult = multiplyJava(a, b);
                javaTimes[i] = System.nanoTime() - start;

                start = System.nanoTime();
                double[] nativeResult = NativeMatrix.multiply(a.values, b.values, n);
                nativeTimes[i] = System.nanoTime() - start;
                if (nativeResult == null || javaResult.values.length != nativeResult.length) {
                    throw new AssertionError("Native multiplication returned invalid result");
                }
                for (int j = 0; j < javaResult.values.length; j++) {
                    if (Math.abs(javaResult.values[j] - nativeResult[j]) > 1e-8) {
                        throw new AssertionError("Java/C mismatch at index " + j);
                    }
                }
            }
            System.out.printf("n=%d;repeats=%d;java_median_ms=%.3f;c_median_ms=%.3f%n",
                    n, repetitions, median(javaTimes) / 1e6, median(nativeTimes) / 1e6);
        }
    }
}
