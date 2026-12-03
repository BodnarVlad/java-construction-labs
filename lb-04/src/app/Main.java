package app;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

record Row(String label, int total) {
    Row { Objects.requireNonNull(label); }
}

interface DataSource { List<Row> read(); }
interface ReportFormat { String render(List<Row> rows); }
interface PageableReport extends ReportFormat { List<String> pages(List<Row> rows, int size); }

abstract class LineFormat implements ReportFormat {
    @Override public final String render(List<Row> rows) {
        return String.join("\n", rows.stream().map(this::row).toList());
    }
    protected abstract String row(Row row);
}

final class TextFormat extends LineFormat implements PageableReport {
    @Override protected String row(Row row) { return row.label() + ": " + row.total(); }
    @Override public List<String> pages(List<Row> rows, int size) {
        if (size <= 0) throw new IllegalArgumentException("Page size must be positive");
        List<String> result = new ArrayList<>();
        for (int from = 0; from < rows.size(); from += size) {
            int to = from + Math.min(size, rows.size() - from);
            result.add(render(rows.subList(from, to)));
        }
        return List.copyOf(result);
    }
}

final class CsvFormat extends LineFormat {
    @Override protected String row(Row row) {
        return "\"" + row.label().replace("\"", "\"\"") + "\"," + row.total();
    }
}

final class HtmlFormat implements ReportFormat {
    @Override public String render(List<Row> rows) {
        return "<ul>" + String.join("", rows.stream().map(row ->
            "<li>" + escape(row.label()) + ": " + row.total() + "</li>").toList()) + "</ul>";
    }
    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

record InMemorySource(List<Row> rows) implements DataSource {
    InMemorySource { rows = List.copyOf(rows); }
    @Override public List<Row> read() { return rows; }
}

final class FixedExampleSource implements DataSource {
    @Override public List<Row> read() { return List.of(new Row("Повернення", 2)); }
}

final class ReportService {
    private final DataSource source;
    private final ReportFormat format;
    ReportService(DataSource source, ReportFormat format) {
        this.source = Objects.requireNonNull(source);
        this.format = Objects.requireNonNull(format);
    }
    String generate() { return format.render(source.read()); }
}

public final class Main {
    public static void main(String[] args) {
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        DataSource original = new InMemorySource(List.of(new Row("Продажі", 12), new Row("Кабелі & адаптери", 5)));
        DataSource alternative = new FixedExampleSource();
        PageableReport text = new TextFormat();
        ReportFormat csv = new CsvFormat();
        var initial = new ReportService(original,text).generate();
        var changedSource = new ReportService(alternative,text).generate();
        var changedFormat = new ReportService(original,csv).generate();
        var newFormat = new ReportService(original,new HtmlFormat()).generate();
        int pages = text.pages(original.read(),1).size();
        out.println("TEXT:\n"+initial);
        out.println("ALT SOURCE:\n"+changedSource);
        out.println("CSV:\n"+changedFormat);
        out.println("HTML:\n"+newFormat);
        out.println("PAGES: "+pages);
        if (!initial.contains("Продажі: 12") || !changedSource.equals("Повернення: 2")
                || !changedFormat.startsWith("\"Продажі\",12") || !newFormat.contains("&amp;") || pages != 2) {
            throw new AssertionError("Невірний звіт");
        }
    }
}
