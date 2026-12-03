package app;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

abstract class Document {
    final String title;
    Document(String title) { this.title = title; }
    abstract String content();
}

interface Printable {
    default String format() { return "друк"; }
    String print();
}

interface Exportable {
    default String format() { return "експорт"; }
    String export();
}

final class Report extends Document implements Printable, Exportable {
    Report(String title) { super(title); }
    @Override String content() { return "Звіт: " + title; }
    @Override public String format() { return Printable.super.format() + " і " + Exportable.super.format(); }
    @Override public String print() { return "PDF: " + content(); }
    @Override public String export() { return "TXT: " + content(); }
}

final class Letter extends Document {
    Letter(String title) { super(title); }
    @Override String content() { return "Лист: " + title; }
}

interface Notifier {
    String preview(String message);
}

final class EmailNotifier implements Notifier {
    @Override public String preview(String message) { return "Email (демо): " + message; }
}

final class SmsNotifier implements Notifier {
    @Override public String preview(String message) { return "SMS (демо): " + message; }
}

final class FixedService {
    private final Notifier notifier = new EmailNotifier();
    String scheduled(Document document) { return notifier.preview(document.content()); }
}

final class DocumentService {
    private final Notifier notifier;
    DocumentService(Notifier notifier) { this.notifier = notifier; }
    String scheduled(Document document) { return notifier.preview(document.content()); }
}

public final class Main {
    public static void main(String[] args) {
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        Report report = new Report("Підсумок");
        Printable printable = report;
        Exportable exportable = report;
        Document letter = new Letter("Оновлення");
        out.println(printable.print());
        out.println(exportable.export());
        out.println(report.format());
        out.println(new FixedService().scheduled(report));
        String email = new DocumentService(new EmailNotifier()).scheduled(letter);
        String sms = new DocumentService(new SmsNotifier()).scheduled(letter);
        out.println(email);
        out.println(sms);
        if (!email.startsWith("Email") || !sms.startsWith("SMS") || !report.format().equals("друк і експорт")) {
            throw new AssertionError("Невірний сценарій");
        }
    }
}
