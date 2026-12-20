package ru.nsu.glushko.lab09;

import java.util.Locale;
import java.util.Optional;

public final class AnalysisExample {
    public long sumPositive(int[] values) {
        if (values == null) return 0L;
        long sum = 0L;
        for (int value : values) if (value > 0) sum += value;
        return sum;
    }

    public Optional<String> normalize(String value) {
        return Optional.ofNullable(value)
                .map(String::trim)
                .filter(text -> !text.isEmpty())
                .map(text -> text.toLowerCase(Locale.ROOT));
    }
}
