package ru.nsu.glushko.lab03;

public final class NativeDemo {
    private NativeDemo() {}

    public static void main(String[] args) {
        NativeOps.Bean bean = new NativeOps.Bean();
        System.out.println("UTF-16 length: " + NativeOps.stringLength("Привет 😀"));
        NativeOps.updateBean(bean, 42);

        long box = NativeOps.createBox(77);
        long allocation = NativeOps.allocate1Kb();
        try {
            System.out.println("bean.number=" + bean.number);
            System.out.println("native box=" + NativeOps.readBox(box));
            System.out.println("allocated address=" + allocation);
        } finally {
            NativeOps.freeMemory(allocation);
            NativeOps.freeBox(box);
        }
    }
}
