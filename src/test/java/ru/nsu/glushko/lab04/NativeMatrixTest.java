package ru.nsu.glushko.lab04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativeMatrixTest {
    @Test void nativeAndJavaMultiplicationMatchEveryElement() {
        double[] a = {1, 2, 3, 4};
        double[] b = {5, 6, 7, 8};
        assertArrayEquals(MatrixBenchmark.multiplyJava(a, b, 2),
                NativeMatrix.multiply(a, b, 2), 1e-10);
    }

    @Test void nativeRejectsInvalidDimensions() {
        assertNull(NativeMatrix.multiply(new double[3], new double[3], 2));
        assertNull(NativeMatrix.multiply(new double[0], new double[0], 0));
    }
}
