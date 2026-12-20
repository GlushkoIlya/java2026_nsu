package ru.nsu.glushko.lab01;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MemoryProbe {
    private MemoryProbe() {}

    public record Snapshot(long maxBytes, long totalBytes, long freeBytes, long usedBytes) {}

    private static final class Payload {
        private final byte[] bytes = new byte[65_536];
        private final int[] values = new int[1_024];
        private final String label = "retained-payload";
    }

    public static Snapshot snapshot() {
        Runtime runtime = Runtime.getRuntime();
        long total = runtime.totalMemory();
        long free = runtime.freeMemory();
        return new Snapshot(runtime.maxMemory(), total, free, total - free);
    }

    public static void writeCsv(Path output, int samples, long delayMillis)
            throws IOException, InterruptedException {
        if (samples <= 0 || delayMillis < 0)
            throw new IllegalArgumentException("samples must be positive and delayMillis non-negative");
        List<Payload> retained = new ArrayList<>();
        try (BufferedWriter writer = Files.newBufferedWriter(output)) {
            writer.write("sample,max_bytes,total_bytes,free_bytes,used_bytes");
            writer.newLine();
            for (int i = 0; i < samples; i++) {
                retained.add(new Payload());
                if (retained.size() > 64) retained.remove(0);
                Snapshot s = snapshot();
                writer.write(String.format(Locale.ROOT, "%d,%d,%d,%d,%d",
                        i, s.maxBytes(), s.totalBytes(), s.freeBytes(), s.usedBytes()));
                writer.newLine();
                if (delayMillis > 0) Thread.sleep(delayMillis);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        int samples = args.length > 0 ? Integer.parseInt(args[0]) : 1_000;
        long delayMillis = args.length > 1 ? Long.parseLong(args[1]) : 10L;
        writeCsv(Path.of("memory.csv"), samples, delayMillis);
        System.out.println("Wrote memory.csv; last snapshot=" + snapshot());
    }
}
