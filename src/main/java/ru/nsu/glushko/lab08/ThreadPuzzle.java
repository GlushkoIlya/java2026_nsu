package ru.nsu.glushko.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Exact lab workload: 100 thread starts, 100 interrupts, then repeat; two call cascades run concurrently.
 * Use --profile for the smaller CPU/sleep/monitor/allocation workload used in JFR tutorials.
 */
public final class ThreadPuzzle {
    private static volatile long checksum;
    private static volatile byte[] allocationSink;
    private ThreadPuzzle() {}

    public static void main(String[] args) throws InterruptedException {
        if (List.of(args).contains("--profile")) {
            ProfilerWorkload.run(args);
            return;
        }
        runLifecycle();
    }

    private static void runLifecycle() throws InterruptedException {
        AtomicLong sequence = new AtomicLong();
        Thread aWorker = new Thread(() -> periodic("a", ThreadPuzzle::a), "cascade-a");
        Thread bWorker = new Thread(() -> periodic("b", ThreadPuzzle::b), "cascade-b");
        aWorker.setDaemon(true);
        bWorker.setDaemon(true);
        aWorker.start();
        bWorker.start();

        List<Thread> sleepers = new ArrayList<>(100);
        long step = 0;
        while (!Thread.currentThread().isInterrupted()) {
            if (step < 100) {
                long id = sequence.incrementAndGet();
                Thread sleeper = new Thread(ThreadPuzzle::sleepUntilInterrupted, "lifecycle-sleeper-" + id);
                sleeper.setDaemon(true);
                sleepers.add(sleeper);
                sleeper.start();
            } else {
                int index = sleepers.size() - 1;
                if (index >= 0) {
                    Thread sleeper = sleepers.remove(index);
                    sleeper.interrupt();
                    sleeper.join(1_000);
                }
            }
            step = (step + 1) % 200;
            Thread.sleep(100);
        }
    }

    private static void sleepUntilInterrupted() {
        while (!Thread.currentThread().isInterrupted()) {
            try { Thread.sleep(60_000); }
            catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
        }
    }

    private static void periodic(String name, Runnable task) {
        while (!Thread.currentThread().isInterrupted()) {
            long started = System.nanoTime();
            task.run();
            long elapsed = System.nanoTime() - started;
            System.out.println(name + " cascade finished in " + TimeUnit.NANOSECONDS.toMillis(elapsed) + " ms");
            try { Thread.sleep(1_000); }
            catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
        }
    }

    static void a() { sleep(1_000); a1(); }
    static void a1() { sleep(2_000); a2(); }
    static void a2() { sleep(3_000); }

    static void b() { multiplyLoop(); b1(); }
    static void b1() { multiplyLoop(); b2(); }
    static void b2() { multiplyLoop(); }

    private static void multiplyLoop() {
        double value = ThreadLocalRandom.current().nextDouble();
        for (int i = 0; i < 100_000; i++) {
            value *= ThreadLocalRandom.current().nextDouble(0.5, 1.5);
            if ((i & 1023) == 0) Thread.yield();
        }
        checksum = Double.doubleToRawLongBits(value);
    }

    private static void sleep(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
    }

    private static final class ProfilerWorkload {
        static void run(String[] args) throws InterruptedException {
            int seconds = 15;
            boolean forever = List.of(args).contains("--forever");
            for (String arg : args) if (arg.startsWith("--seconds="))
                seconds = Integer.parseInt(arg.substring("--seconds=".length()));
            AtomicLong allocated = new AtomicLong();
            Object monitor = new Object();
            List<Thread> workers = List.of(
                    worker("sleep", () -> sleep(500)),
                    worker("cpu", () -> { for (int i = 0; i < 200_000; i++) allocated.addAndGet(i); }),
                    worker("lock-1", () -> { synchronized (monitor) { sleep(25); } }),
                    worker("lock-2", () -> { synchronized (monitor) { sleep(25); } }),
                    worker("allocation", () -> {
                        byte[] bytes = new byte[64 * 1024];
                        bytes[0] = 1;
                        allocationSink = bytes;
                        allocated.addAndGet(bytes[0]);
                    })
            );
            workers.forEach(Thread::start);
            try {
                if (forever) new CountDownLatch(1).await();
                else Thread.sleep(TimeUnit.SECONDS.toMillis(seconds));
            } finally {
                workers.forEach(Thread::interrupt);
                for (Thread worker : workers) worker.join(2_000);
            }
        }

        private static Thread worker(String name, Runnable action) {
            return new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) action.run();
            }, "profile-" + name);
        }
    }
}
