package ru.nsu.glushko.lab09;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AnalysisExampleTest {
    @Test void sumPositiveHandlesNullEmptyAndNegativeValues() {
        var example = new AnalysisExample();
        assertEquals(0L, example.sumPositive(null));
        assertEquals(0L, example.sumPositive(new int[0]));
        assertEquals(3L, example.sumPositive(new int[]{-1, 1, 2, -9}));
    }

    @Test void sumPositiveDoesNotOverflowInt() {
        assertEquals(4_294_967_296L,
                new AnalysisExample().sumPositive(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, 2}));
    }

    @Test void normalizeIsLocaleIndependentAndFiltersBlankValues() {
        var example = new AnalysisExample();
        assertEquals("ok", example.normalize(" OK ").orElseThrow());
        assertTrue(example.normalize(" \t ").isEmpty());
        assertTrue(example.normalize(null).isEmpty());
    }
}
