package app;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

interface Keyed<K> { K key(); }

final class Store<K, T extends Keyed<K>> implements Iterable<T> {
    private final Map<K,T> entries = new LinkedHashMap<>();
    boolean add(T item) { return entries.putIfAbsent(item.key(), item) == null; }
    Optional<T> find(K key) { return Optional.ofNullable(entries.get(key)); }
    int size() { return entries.size(); }
    List<T> sorted(Comparator<? super T> order) {
        var copy = new ArrayList<>(entries.values());
        copy.sort(order);
        return List.copyOf(copy);
    }
    @Override public Iterator<T> iterator() { return List.copyOf(entries.values()).iterator(); }
}

record Issue(String key, String title, int storyPoints) implements Keyed<String> {}
record Member(String key, String name, int closed) implements Keyed<String> {}

public final class Main {
    private interface Parser<T> { T parse(String[] fields); }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("Usage: app.Main issues.txt members.txt");
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        var issues = new Store<String,Issue>();
        var members = new Store<String,Member>();
        int issueRows = load(Path.of(args[0]),issues,Main::issue);
        int memberRows = load(Path.of(args[1]),members,Main::member);
        inspect(out,"Задачі",issueRows,issues,Comparator.comparingInt(Issue::storyPoints));
        inspect(out,"Учасники",memberRows,members,Comparator.comparingInt(Member::closed));
    }

    private static Issue issue(String[] fields) { return new Issue(fields[0],fields[1],Integer.parseInt(fields[2])); }
    private static Member member(String[] fields) { return new Member(fields[0],fields[1],Integer.parseInt(fields[2])); }

    private static <T extends Keyed<String>> int load(Path source, Store<String,T> output, Parser<T> parser)
            throws IOException {
        try (var input = Files.newBufferedReader(source,StandardCharsets.UTF_8)) {
            input.readLine();
            int rows = 0;
            String line;
            while ((line = input.readLine()) != null) {
                rows++;
                String[] fields = line.split(";",-1);
                if (fields.length != 3) throw new IOException("Пошкоджений рядок " + (rows + 1));
                output.add(parser.parse(fields));
            }
            return rows;
        }
    }

    private static <T extends Keyed<String>> void inspect(PrintWriter out,String label,int rows,Store<String,T> data,
                                                          Comparator<T> order) {
        int traversed = 0;
        String first = null, second = null;
        for (T item : data) {
            if (traversed == 0) first = item.key();
            if (traversed == 1) second = item.key();
            traversed++;
        }
        List<T> sorted = data.sorted(order);
        if (traversed != data.size() || sorted.size() != data.size()) throw new AssertionError();
        out.println(label + ": рядків " + rows + ", записів " + data.size() + ", дублікатів " + (rows-data.size()));
        if (first != null) out.println("Пошук " + first + ": " + data.find(first).orElseThrow());
        if (second != null) out.println("Пошук " + second + ": " + data.find(second).orElseThrow());
        out.println("Пошук відсутнього ключа: " + data.find("__ABSENT__").isEmpty());
        for (T item : sorted) out.println(item);
        try {
            sorted.clear();
        } catch (UnsupportedOperationException expected) {
            out.println("Виданий список незмінний.");
            return;
        }
        throw new AssertionError();
    }
}
