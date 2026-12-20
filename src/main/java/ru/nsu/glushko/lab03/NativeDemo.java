package ru.nsu.glushko.lab03;

import ru.nsu.glushko.lab01.MemoryProbe;

public final class NativeDemo {
    private NativeDemo() {}

    public static void main(String[] args) {
        NativeOps.Bean bean = new NativeOps.Bean();
        bean.number = 10;
        bean.longValue = 32;
        System.out.println("UTF-16 length: " + NativeOps.stringLength("Привет 😀"));

        MemoryProbe.Snapshot before = MemoryProbe.snapshot();
        long allocation = NativeOps.allocate1Kb();
        MemoryProbe.Snapshot after = MemoryProbe.snapshot();
        System.out.println("Runtime heap before native malloc: " + before);
        System.out.println("Runtime heap after native malloc:  " + after);
        System.out.println("malloc(1 KiB) address=" + allocation + " (outside Java heap)");
        try {
            NativeOps.updateBean(bean, 42);
            System.out.println("bean.number=" + bean.number);
            System.out.println("C called Bean.calculate(): " + NativeOps.callBeanMethod(bean, 100));
            long box = NativeOps.createBox(77);
            try {
                System.out.println("native box=" + NativeOps.readBox(box));
            } finally {
                NativeOps.freeBox(box);
            }
            try {
                NativeOps.nativeFailureDemo();
            } catch (IllegalStateException expected) {
                System.out.println("Native call chain raised Java exception: " + expected.getMessage());
                expected.printStackTrace(System.out);
            }
        } finally {
            NativeOps.freeMemory(allocation);
        }
    }
}
