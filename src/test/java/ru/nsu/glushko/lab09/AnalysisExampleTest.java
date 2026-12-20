package ru.nsu.glushko.lab09;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class AnalysisExampleTest{@Test void operations(){var a=new AnalysisExample();assertEquals(3,a.sumPositive(new int[]{-2,1,2}));assertEquals(0,a.sumPositive(null));assertEquals("java",a.normalize(" Java ").orElseThrow());assertTrue(a.normalize(" ").isEmpty());}}