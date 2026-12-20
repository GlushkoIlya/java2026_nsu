package ru.nsu.glushko.lab07;

public final class AgentDemo {
    private AgentDemo() {}

    @Trace
    public static String greet(String name) { return "Hello, " + name; }

    @Trace
    public static int sometimesFails() {
        if (System.nanoTime() % 3 != 0) throw new IllegalStateException("intentional demo exception");
        return 7;
    }

    public static void main(String[] args) {
        System.out.println(greet("Java"));
        try { System.out.println(sometimesFails()); }
        catch (IllegalStateException expected) {
            System.out.println("Observed original exception: " + expected.getMessage());
        }
    }
}
