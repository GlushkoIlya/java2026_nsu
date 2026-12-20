package ru.nsu.glushko.lab05;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Small, intentionally branch- and loop-rich class for javap/Recaf exercises. */
public final class BytecodeDemo {
    private BytecodeDemo() {}

    public static int stringLength(String value) {
        return value == null ? 0 : value.length();
    }

    public static int call(Value value) {
        return value.value();
    }

    public static void change(Value value, int newValue) {
        value.value = newValue;
    }

    public static final class Value {
        public int value;
        public Value(int value) { this.value = value; }
        public int value() { return value; }
        @Override public String toString() { return Integer.toString(value); }
    }

    static void insertionSort(List<Value> values) {
        for (int i = 1; i < values.size(); i++) {
            Value current = values.get(i);
            int j = i - 1;
            while (j >= 0 && values.get(j).value > current.value) {
                values.set(j + 1, values.get(j));
                j--;
            }
            values.set(j + 1, current);
        }
    }

    public static void main(String[] args) {
        Random random = new Random(4);
        List<Value> values = new ArrayList<>();
        for (int i = 0; i < 12; i++) values.add(new Value(random.nextInt(100)));
        insertionSort(values);
        System.out.println(values);
    }
}
