package ru.nsu.glushko.lab01;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Locale;

public final class MemoryProbe {
    private MemoryProbe() {}

    public record Snapshot(long maxBytes, long totalBytes, long freeBytes, long usedBytes) {}

    private static final class Payload {
        private final byte[] bytes = new byte[64 * 1024];
        private final long[] counters = new long[512];
        private final String[] labels = {"heap", "allocation", "sample-" + System.nanoTime()};
    }

    public static Snapshot snapshot() {
        Runtime runtime = Runtime.getRuntime();
        long total = runtime.totalMemory();
        long free = runtime.freeMemory();
        return new Snapshot(runtime.maxMemory(), total, free, total - free);
    }

    /** Finite mode for tests and reproducible short captures. */
    public static void writeCsv(Path output, int samples, long delayMillis)
            throws IOException, InterruptedException {
        if (samples <= 0 || delayMillis < 0) {
            throw new IllegalArgumentException("samples must be positive and delayMillis non-negative");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(output)) {
            writeHeader(writer);
            ArrayDeque<Payload> retained = new ArrayDeque<>();
            for (int i = 0; i < samples; i++) {
                retainPayload(retained);
                writeSample(writer, i, snapshot());
                writer.flush();
                if (delayMillis > 0) Thread.sleep(delayMillis);
            }
        }
    }

    /** Default experiment: allocate continuously, retain a moving working set and sample until Ctrl+C. */
    public static void runForever(Path output, long delayMillis)
            throws IOException, InterruptedException {
        if (delayMillis <= 0) throw new IllegalArgumentException("delayMillis must be positive");
        try (BufferedWriter writer = Files.newBufferedWriter(output)) {
            writeHeader(writer);
            ArrayDeque<Payload> retained = new ArrayDeque<>();
            long sample = 0;
            while (!Thread.currentThread().isInterrupted()) {
                retainPayload(retained);
                writeSample(writer, sample++, snapshot());
                writer.flush();
                Thread.sleep(delayMillis);
            }
        }
    }

    private static void retainPayload(ArrayDeque<Payload> retained) {
        retained.addLast(new Payload());
        if (retained.size() > 64) retained.removeFirst();
    }

    private static void writeHeader(BufferedWriter writer) throws IOException {
        writer.write("sample,max_bytes,total_bytes,free_bytes,used_bytes");
        writer.newLine();
    }

    private static void writeSample(BufferedWriter writer, long sample, Snapshot s) throws IOException {
        writer.write(String.format(Locale.ROOT, "%d,%d,%d,%d,%d",
                sample, s.maxBytes(), s.totalBytes(), s.freeBytes(), s.usedBytes()));
        writer.newLine();
    }

    public static void main(String[] args) throws Exception {
        Path output = Path.of("memory.csv");
        long delayMillis = 100L;
        int samples = -1;
        boolean finiteMode = false;
        for (String arg : args) {
            if (arg.startsWith("--output=")) output = Path.of(arg.substring("--output=".length()));
            else if (arg.startsWith("--delay-ms=")) delayMillis = Long.parseLong(arg.substring("--delay-ms=".length()));
            else if (arg.startsWith("--samples=")) {
                samples = Integer.parseInt(arg.substring("--samples=".length()));
                finiteMode = true;
            } else throw new IllegalArgumentException("Unknown option: " + arg);
        }
        if (finiteMode) writeCsv(output, samples, delayMillis);
        else runForever(output, delayMillis);
        System.out.println("CSV written to " + output.toAbsolutePath());
    }
}
