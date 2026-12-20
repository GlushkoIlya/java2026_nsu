package ru.nsu.glushko.lab02;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class HeapAndThreadsDemo {
    static final class Singleton {
        static final Singleton INSTANCE = new Singleton();
        private Singleton() {}
    }

    static final class Bean {
        String name;
        byte[] bytes = new byte[4096];
        ArrayList<Integer> values = new ArrayList<>(List.of(1, 2, 3, 4));
        int counter = 17;
        long sequence = System.nanoTime();
        double ratio = 0.5;
        boolean active = true;
        Bean self;
        Bean next;
        Object[] references = new Object[3];

        Bean(String name) {
            this.name = name;
            self = this;
            references[0] = bytes;
            references[1] = values;
            references[2] = this;
        }
    }

    static final List<Bean> ROOTS = new ArrayList<>();

    private HeapAndThreadsDemo() {}

    private static final class SleepingWorker implements Runnable {
        private final Singleton singleton;
        private final Bean bean;

        private SleepingWorker(Singleton singleton, Bean bean) {
            this.singleton = singleton;
            this.bean = bean;
        }

        @Override public void run() {
            while (!Thread.currentThread().isInterrupted()) {
                // Touch the references so they remain live in the worker's object graph.
                if (singleton == null || bean == null) throw new IllegalStateException("unreachable");
                try {
                    Thread.sleep(60_000);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        List<String> options = Arrays.asList(args);
        int seconds = -1;
        for (String arg : args) {
            if (arg.startsWith("--seconds=")) seconds = Integer.parseInt(arg.substring("--seconds=".length()));
        }
        if (seconds == 0 || seconds < -1) throw new IllegalArgumentException("--seconds must be positive");

        Bean first = null;
        Bean previous = null;
        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Bean bean = new Bean("bean-" + i);
            if (first == null) first = bean;
            if (previous != null) previous.next = bean;
            previous = bean;
            ROOTS.add(bean);

            Thread worker = new Thread(new SleepingWorker(Singleton.INSTANCE, bean), "heap-sleeper-" + i);
            worker.start();
            workers.add(worker);
        }
        previous.next = first;

        try {
            System.out.println("PID=" + ProcessHandle.current().pid());
            System.out.println("Singleton=" + System.identityHashCode(Singleton.INSTANCE));
            System.out.println("Created a rooted Bean ring and " + workers.size() + " workers.");
            if (options.contains("--oom")) {
                List<byte[]> leak = new ArrayList<>();
                while (true) leak.add(new byte[1 << 20]);
            }
            if (seconds > 0) TimeUnit.SECONDS.sleep(seconds);
            else new CountDownLatch(1).await();
        } finally {
            workers.forEach(Thread::interrupt);
            for (Thread worker : workers) worker.join(2_000);
        }
    }
}
