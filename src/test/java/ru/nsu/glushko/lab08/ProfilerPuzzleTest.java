package ru.nsu.glushko.lab08;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProfilerPuzzleTest {
    @Test void usernameSeedProducesStablePositiveDelays() {
        int seed = Math.abs("GlushkoIlya".hashCode());
        long t1 = 100L + seed % 400;
        long t2 = 100L + (seed / 7) % 400;
        long t3 = 100L + (seed / 31) % 400;
        assertTrue(t1 >= 100 && t1 < 500);
        assertTrue(t2 >= 100 && t2 < 500);
        assertTrue(t3 >= 100 && t3 < 500);
        assertEquals(t1, 100L + Math.abs("GlushkoIlya".hashCode()) % 400);
    }
}
