package ru.nsu.glushko.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/** Profiler workload: sleeping, CPU, lock contention and short-lived allocation. */
public final class ThreadPuzzle {
    private static volatile byte[] allocationSink;
    private ThreadPuzzle() {}

    public static void main(String[] args) throws InterruptedException {
        boolean forever = List.of(args).contains("--forever");
        int seconds = 15;
        for (String arg : args)
            if (arg.startsWith("--seconds=")) seconds = Integer.parseInt(arg.substring("--seconds=".length()));
        if (seconds <= 0) throw new IllegalArgumentException("--seconds must be positive");

        ExecutorService workers = Executors.newFixedThreadPool(6, new NamedThreadFactory());
        Object lock = new Object();
        AtomicLong checksum = new AtomicLong();
        List<Future<?>> tasks = new ArrayList<>();
        tasks.add(workers.submit(ThreadPuzzle::sleepingTask));
        tasks.add(workers.submit(() -> cpuTask(checksum)));
        tasks.add(workers.submit(() -> lockTask(lock)));
        tasks.add(workers.submit(() -> lockTask(lock)));
        tasks.add(workers.submit(() -> allocationTask(checksum)));
        tasks.add(workers.submit(() -> allocationTask(checksum)));

        System.out.println("Profiler workload started: sleeping, CPU, monitor contention and allocation.");
        try {
            if (forever) new CountDownLatch(1).await();
            else Thread.sleep(TimeUnit.SECONDS.toMillis(seconds));
        } finally {
            tasks.forEach(task -> task.cancel(true));
            workers.shutdownNow();
            if (!workers.awaitTermination(5, TimeUnit.SECONDS))
                System.err.println("Some profiler workers did not stop within 5 seconds");
        }
        System.out.println("Profiler workload stopped; checksum=" + checksum.get());
    }

    private static void sleepingTask() {
        while (!Thread.currentThread().isInterrupted()) {
            try { Thread.sleep(800); }
            catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
        }
    }

    private static void cpuTask(AtomicLong checksum) {
        long value = 1;
        while (!Thread.currentThread().isInterrupted()) {
            value = value * 1664525 + 1013904223;
            checksum.lazySet(value);
        }
    }

    private static void lockTask(Object lock) {
        while (!Thread.currentThread().isInterrupted()) {
            synchronized (lock) {
                try { Thread.sleep(25); }
                catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    private static void allocationTask(AtomicLong checksum) {
        while (!Thread.currentThread().isInterrupted()) {
            byte[] sample = new byte[64 * 1024];
            sample[0] = (byte) checksum.get();
            allocationSink = sample; // Escape the array so the JIT cannot eliminate the allocation.
            checksum.addAndGet(sample[0] + 1);
        }
    }

    private static final class NamedThreadFactory implements ThreadFactory {
        private final AtomicLong sequence = new AtomicLong();
        @Override public Thread newThread(Runnable task) {
            return new Thread(task, "profiler-worker-" + sequence.incrementAndGet());
        }
    }
}
