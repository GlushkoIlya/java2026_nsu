package ru.nsu.glushko.lab07;

import java.util.concurrent.atomic.AtomicInteger;

public final class AgentDemo {
    private static final AtomicInteger ATTEMPTS = new AtomicInteger();
    private AgentDemo() {}

    @Trace
    public static String greet(String name) { return "Hello, " + name; }

    @Trace
    public static String retriesTwice() {
        if (ATTEMPTS.incrementAndGet() < 3) throw new IllegalStateException("retry me");
        return "succeeded after three attempts";
    }

    public static void main(String[] args) {
        System.out.println(greet("Java"));
        System.out.println(retriesTwice());
    }
}
