package ru.nsu.glushko.lab03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativeOpsTest {
    @Test void nativeStringLengthUsesJavaUtf16CodeUnits() {
        assertEquals(0, NativeOps.stringLength(null));
        assertEquals(5, NativeOps.stringLength("Привет".substring(0, 2) + "т"));
        assertEquals(2, NativeOps.stringLength("😀"));
    }

    @Test void nativeBeanAndAllocationLifecycle() {
        NativeOps.Bean bean = new NativeOps.Bean();
        NativeOps.updateBean(bean, 123);
        assertEquals(123, bean.number);

        long box = NativeOps.createBox(456);
        assertNotEquals(0, box);
        try { assertEquals(456, NativeOps.readBox(box)); }
        finally { NativeOps.freeBox(box); }

        long memory = NativeOps.allocate1Kb();
        assertNotEquals(0, memory);
        NativeOps.freeMemory(memory);
    }
}
