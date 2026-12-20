package ru.nsu.glushko.lab02;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class HeapAndThreadsDemo {
    static class Singleton { static final Singleton INSTANCE = new Singleton(); }
    static class Bean {
        String name;
        byte[] data = new byte[4096];
        int[] values = new int[128];
        Bean self, next;
        Bean(String name) { this.name = name; self = this; }
    }

    static final List<Bean> ROOTS = new ArrayList<>();

    private HeapAndThreadsDemo() {}

    public static void main(String[] args) throws Exception {
        List<String> options = Arrays.asList(args);
        int seconds = -1;
        for (String arg : args)
            if (arg.startsWith("--seconds=")) seconds = Integer.parseInt(arg.substring("--seconds=".length()));
        if (seconds == 0 || seconds < -1) throw new IllegalArgumentException("--seconds must be positive");

        Bean first = null, last = null;
        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Bean bean = new Bean("bean-" + i);
            if (first == null) first = bean;
            if (last != null) last.next = bean;
            last = bean;
            ROOTS.add(bean);

            Thread worker = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    try { Thread.sleep(60_000); }
                    catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, "sleeper-" + i);
            worker.start();
            workers.add(worker);
        }
        last.next = first;

        try {
            if (options.contains("--oom")) {
                List<byte[]> leak = new ArrayList<>();
                while (true) leak.add(new byte[1 << 20]);
            }
            System.out.println("PID=" + ProcessHandle.current().pid());
            System.out.println("Created " + ROOTS.size() + " rooted objects and " + workers.size() + " sleeping threads.");
            if (seconds > 0) TimeUnit.SECONDS.sleep(seconds);
            else new CountDownLatch(1).await();
        } finally {
            workers.forEach(Thread::interrupt);
            for (Thread worker : workers) worker.join(2_000);
        }
    }
}
