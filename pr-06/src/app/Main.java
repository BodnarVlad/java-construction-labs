package app;

import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

public final class Main {
    static final class Box<T> {
        T value;
        void put(T item) { value = item; }
        T get() { return value; }
    }

    static final class ObjectBox {
        Object value;
        void put(Object item) { value = item; }
        Object get() { return value; }
    }

    static class Issue {
        String key;
        final String title;
        final int points;

        Issue(String key, String title, int points) {
            this.key = key;
            this.title = title;
            this.points = points;
        }
    }

    static final class EqualsOnly extends Issue {
        EqualsOnly(String key) { super(key, "Sample task", 2); }
        @Override public boolean equals(Object item) {
            return item instanceof EqualsOnly issue && key.equals(issue.key);
        }
    }

    static final class FullEquality extends Issue {
        FullEquality(String key) { super(key, "Sample task", 2); }
        @Override public boolean equals(Object item) {
            return item instanceof FullEquality issue && key.equals(issue.key);
        }
        @Override public int hashCode() { return key.hashCode(); }
    }

    static <T> T first(List<T> entries) { return entries.getFirst(); }
    static double total(List<? extends Number> entries) {
        double sum = 0;
        for (Number entry : entries) sum += entry.doubleValue();
        return sum;
    }

    public static void main(String[] args) {
        var typed = new Box<Issue>();
        typed.put(new FullEquality("QA-1"));
        var raw = new ObjectBox();
        raw.put("incorrect");
        try {
            System.out.println(((Issue) raw.get()).key);
        } catch (ClassCastException error) {
            error.printStackTrace(System.out);
        }
        System.out.println("Typed and wildcard: " + first(List.of(typed.get())).key
                + ", " + total(List.of(5, 8)) + ", " + total(List.<Number>of(2.5, 5)));

        var baseline = new ArrayList<FullEquality>();
        for (int i = 0; i < 100_000; i++) baseline.add(new FullEquality("QA-" + i));
        FullEquality query = new FullEquality("QA-75000");
        FullEquality extra = new FullEquality("NEW");
        for (int trial = 1; trial <= 4; trial++) {
            var array = new ArrayList<>(baseline);
            var linked = new LinkedList<>(baseline);
            var hashes = new HashSet<>(baseline);
            System.out.printf(java.util.Locale.ROOT, "Trial %d | %.3f | %.3f | %.3f | %.3f | %.3f%n", trial,
                    insert(array, extra), insert(linked, extra), contains(array, query),
                    contains(linked, query), contains(hashes, query));
        }

        var demo = new ArrayList<>(List.of(1, 2, 4, 6, 7));
        try {
            for (Integer value : demo) if (value % 2 == 0) demo.remove(value);
        } catch (ConcurrentModificationException error) {
            error.printStackTrace(System.out);
        }
        demo = new ArrayList<>(List.of(1, 2, 4, 6, 7));
        for (var it = demo.iterator(); it.hasNext();) if (it.next() % 2 == 0) it.remove();
        System.out.println("Iterator: " + demo);
        equality("identity", new Issue("A", "One", 1), new Issue("A", "Two", 2), new Issue("A", "Three", 3));
        equality("equals only", new EqualsOnly("A"), new EqualsOnly("A"), new EqualsOnly("A"));
        equality("equals and hashCode", new FullEquality("A"), new FullEquality("A"), new FullEquality("A"));
        var mutable = new FullEquality("A");
        var set = new HashSet<>(List.of(mutable));
        System.out.println("Before mutation: " + set.contains(mutable));
        mutable.key = "B";
        System.out.println("After mutation: " + set.contains(mutable) + ", size=" + set.size());
    }

    static double insert(List<FullEquality> list, FullEquality extra) {
        long started = System.nanoTime();
        for (int i = 0; i < 1000; i++) list.add(list.size() / 2, extra);
        return (System.nanoTime() - started) / 1_000_000.0;
    }

    static double contains(Collection<FullEquality> items, FullEquality query) {
        long started = System.nanoTime();
        int hits = 0;
        for (int i = 0; i < 1000; i++) if (items.contains(query)) hits++;
        if (hits != 1000) throw new AssertionError("Search failed");
        return (System.nanoTime() - started) / 1_000_000.0;
    }

    static void equality(String label, Issue a, Issue b, Issue query) {
        var set = new HashSet<Issue>();
        set.add(a);
        set.add(b);
        System.out.println(label + ": size=" + set.size() + ", contains=" + set.contains(query));
    }
}
