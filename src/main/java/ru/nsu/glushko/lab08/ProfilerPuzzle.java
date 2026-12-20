package ru.nsu.glushko.lab08;

/**
 * Reproducible substitute for the separately distributed ProfilerPuzzle binary.
 * Total times are inclusive: A=T1+T2+T3+1, B=T2+T3+1, C=T3+1, D=1.
 */
public final class ProfilerPuzzle {
    private ProfilerPuzzle() {}

    public static void main(String[] args) throws InterruptedException {
        if (args.length != 1 || args[0].isBlank()) {
            throw new IllegalArgumentException("Usage: ProfilerPuzzle <student-username>");
        }
        long seed = Integer.toUnsignedLong(args[0].hashCode());
        long t1 = 100L + seed % 400;
        long t2 = 100L + (seed / 7) % 400;
        long t3 = 100L + (seed / 31) % 400;
        System.out.printf("username=%s D=1000ms T1=%dms T2=%dms T3=%dms%n",
                args[0], t1, t2, t3);
        A(t1, t2, t3);
    }

    private static void A(long t1, long t2, long t3) throws InterruptedException {
        Thread.sleep(t1); B(t2, t3);
    }
    private static void B(long t2, long t3) throws InterruptedException {
        Thread.sleep(t2); C(t3);
    }
    private static void C(long t3) throws InterruptedException {
        Thread.sleep(t3); D();
    }
    private static void D() throws InterruptedException { Thread.sleep(1_000); }
}
