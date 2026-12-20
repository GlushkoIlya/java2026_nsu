package ru.nsu.glushko.lab01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MemoryProbeTest {
    @Test void snapshotMaintainsRuntimeMemoryInvariants() {
        MemoryProbe.Snapshot snapshot = MemoryProbe.snapshot();
        assertTrue(snapshot.maxBytes() >= snapshot.totalBytes());
        assertTrue(snapshot.totalBytes() >= snapshot.freeBytes());
        assertEquals(snapshot.totalBytes() - snapshot.freeBytes(), snapshot.usedBytes());
    }

    @Test void invalidSamplingParametersAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> MemoryProbe.writeCsv(java.nio.file.Path.of("unused.csv"), 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> MemoryProbe.writeCsv(java.nio.file.Path.of("unused.csv"), 1, -1));
    }
}
