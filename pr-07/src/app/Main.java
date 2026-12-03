package app;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

record Issue(String key, String title, int points) {}

public final class Main {
    public static void main(String[] args) {
        var issues = List.of(new Issue("APP-10", "Menu", 5), new Issue("APP-11", "Storage", 8),
                new Issue("APP-12", "Tooltip", 1), new Issue("APP-13", "Search", 13),
                new Issue("APP-14", "Export", 5), new Issue("APP-15", "Locale", 3),
                new Issue("APP-16", "Button", 2), new Issue("APP-17", "Settings", 8));
        var anonymous = new Comparator<Issue>() {
            @Override public int compare(Issue a, Issue b) {
                return Integer.compare(a.points(), b.points());
            }
        };
        Comparator<Issue> lambda = (a, b) -> Integer.compare(a.points(), b.points());
        List<Issue> a = sorted(issues, anonymous);
        List<Issue> b = sorted(issues, lambda);
        List<Issue> c = sorted(issues, Comparator.comparingInt(Issue::points));
        System.out.println("Anonymous: " + keys(a));
        System.out.println("Lambda: " + keys(b));
        System.out.println("Method reference: " + keys(c));
        if (!a.equals(b) || !b.equals(c)) throw new AssertionError();
        int loop = 0;
        for (Issue issue : issues) if (issue.points() >= 5) loop += issue.points();
        System.out.println("Without terminal operation:");
        Stream<Issue> lazy = traced(issues);
        System.out.println("End without peek output.");
        System.out.println("With sum:");
        int sum = traced(issues).mapToInt(Issue::points).sum();
        if (sum != loop) throw new AssertionError();
        System.out.println("Loop=" + loop + ", stream=" + sum);
        lazy.close();
        var absent = issues.stream().filter(issue -> issue.points() > 100).findFirst();
        System.out.println(absent);
        try {
            absent.get();
        } catch (NoSuchElementException error) {
            System.out.println(error);
        }
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        out.println("Missing: " + absent.map(Issue::key).orElse("не знайдено"));
        var found = issues.stream().filter(issue -> issue.points() >= 5).findFirst();
        out.println("Found: " + found.map(Issue::key).orElse("не знайдено"));
    }

    private static List<Issue> sorted(List<Issue> issues, Comparator<Issue> order) {
        var result = new ArrayList<>(issues);
        result.sort(order);
        return result;
    }

    private static List<String> keys(List<Issue> issues) {
        return issues.stream().map(Issue::key).toList();
    }

    private static Stream<Issue> traced(List<Issue> issues) {
        return issues.stream().filter(issue -> issue.points() >= 5)
                .peek(issue -> System.out.println("peek " + issue.key()));
    }
}
