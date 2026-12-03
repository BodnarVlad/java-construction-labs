package app;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.stream.Collectors;

record Issue(String key, String status, String assignee, int points) {
    static Issue parse(String row) {
        String[] fields = row.split(";", -1);
        if (fields.length != 4) throw new IllegalArgumentException("Expected four fields");
        return new Issue(fields[0], fields[1], fields[2], Integer.parseInt(fields[3]));
    }
}

public final class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("Usage: app.Main issues.txt KEY");
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        try (var input = Files.lines(Path.of(args[0]), StandardCharsets.UTF_8)) {
            var rows = input.skip(1).map(Issue::parse).toList();
            var unique = rows.stream().distinct().toList();
            out.printf("Рядків: %d, унікальних: %d%n", rows.size(), unique.size());
            out.println("Статус | кількість | story points");
            unique.stream().collect(Collectors.groupingBy(Issue::status, TreeMap::new,
                            Collectors.summarizingInt(Issue::points)))
                    .forEach((status, stats) -> out.printf("%s | %d | %d%n",
                            status, stats.getCount(), stats.getSum()));
            out.println("Топ-5 за story points");
            unique.stream().sorted(Comparator.comparingInt(Issue::points).reversed()
                            .thenComparing(Issue::key)).limit(5)
                    .forEach(issue -> out.printf("%d | %s | %s%n", issue.points(), issue.key(), issue.status()));
            String result = unique.stream().filter(issue -> issue.key().equals(args[1])).findFirst()
                    .map(issue -> "%s / %s / %d".formatted(issue.status(), issue.assignee(), issue.points()))
                    .orElse("не знайдено");
            out.printf("Пошук %s: %s%n", args[1], result);
        }
    }
}
