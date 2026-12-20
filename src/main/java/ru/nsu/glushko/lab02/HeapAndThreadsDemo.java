package ru.nsu.glushko.lab02;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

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
        private final CountDownLatch beansReady;
        private final CountDownLatch ringReady;

        private SleepingWorker(Singleton singleton, CountDownLatch beansReady, CountDownLatch ringReady) {
            this.singleton = singleton;
            this.beansReady = beansReady;
            this.ringReady = ringReady;
        }

        @Override public void run() {
            Bean bean = new Bean(Thread.currentThread().getName());
            synchronized (ROOTS) {
                ROOTS.add(bean);
            }
            beansReady.countDown();
            try {
                ringReady.await();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }

            while (!Thread.currentThread().isInterrupted()) {
                // Keep this thread's own singleton and Bean references live while it sleeps.
                if (singleton == null || bean == null) throw new IllegalStateException("unreachable");
                try {
                    Thread.sleep(60_000);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private static void runOomWorker() throws InterruptedException {
        AtomicReference<OutOfMemoryError> failure = new AtomicReference<>();
        Thread worker = new Thread(() -> {
            List<byte[]> leak = new ArrayList<>();
            try {
                while (true) leak.add(new byte[1 << 20]);
            } catch (OutOfMemoryError exhausted) {
                failure.set(exhausted);
            }
        }, "oom-allocator");
        worker.start();
        worker.join();
        if (failure.get() != null) throw failure.get();
        throw new IllegalStateException("OOM worker terminated unexpectedly");
    }

    public static void main(String[] args) throws Exception {
        List<String> options = Arrays.asList(args);
        int seconds = -1;
        for (String arg : args) {
            if (arg.startsWith("--seconds=")) seconds = Integer.parseInt(arg.substring("--seconds=".length()));
        }
        if (seconds == 0 || seconds < -1) throw new IllegalArgumentException("--seconds must be positive");

        List<Thread> workers = new ArrayList<>();
        CountDownLatch beansReady = new CountDownLatch(10);
        CountDownLatch ringReady = new CountDownLatch(1);
        for (int i = 0; i < 10; i++) {
            Thread worker = new Thread(
                    new SleepingWorker(Singleton.INSTANCE, beansReady, ringReady), "heap-sleeper-" + i);
            worker.start();
            workers.add(worker);
        }
        beansReady.await();
        synchronized (ROOTS) {
            for (int i = 0; i < ROOTS.size(); i++) {
                ROOTS.get(i).next = ROOTS.get((i + 1) % ROOTS.size());
            }
        }
        ringReady.countDown();

        try {
            System.out.println("PID=" + ProcessHandle.current().pid());
            System.out.println("Singleton=" + System.identityHashCode(Singleton.INSTANCE));
            System.out.println("Created a rooted Bean ring and " + workers.size() + " sleeping workers.");
            if (options.contains("--oom")) runOomWorker();
            if (seconds > 0) TimeUnit.SECONDS.sleep(seconds);
            else new CountDownLatch(1).await();
        } finally {
            workers.forEach(Thread::interrupt);
            for (Thread worker : workers) worker.join(2_000);
        }
    }
}
