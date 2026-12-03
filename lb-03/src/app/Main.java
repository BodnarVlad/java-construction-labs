package app;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

abstract class Media {
    private final String title;
    private final int seconds;

    Media(String title, int seconds) {
        if (title == null || title.isBlank() || seconds <= 0) {
            throw new IllegalArgumentException("Потрібні назва й додатна тривалість");
        }
        this.title = title.strip();
        this.seconds = seconds;
    }

    public final int durationSeconds() { return seconds; }
    public final String description() { return title + " — " + details(); }
    protected abstract String details();
}

final class Film extends Media {
    private final String genre;
    Film(String title, int seconds, String genre) { super(title, seconds); this.genre = genre; }
    @Override protected String details() { return "фільм, жанр " + genre; }
}

final class Song extends Media {
    private final String artist;
    Song(String title, int seconds, String artist) { super(title, seconds); this.artist = artist; }
    @Override protected String details() { return "пісня, виконавець " + artist; }
}

final class Podcast extends Media {
    private final int episode;
    Podcast(String title, int seconds, int episode) {
        super(title, seconds);
        if (episode <= 0) throw new IllegalArgumentException("Номер випуску має бути додатним");
        this.episode = episode;
    }
    @Override protected String details() { return "подкаст, випуск №" + episode; }
}

final class AudioBook extends Media {
    AudioBook(String title, int seconds) { super(title, seconds); }
    @Override protected String details() { return "аудіокнига"; }
}

public final class Main {
    public static void main(String[] args) {
        var out = new PrintWriter(System.out,true,StandardCharsets.UTF_8);
        Media film = new Film("Тихий горизонт",6600,"драма");
        Media song = new Song("Ранок",205,"Діти світла");
        Media podcast = new Podcast("Студія коду",1500,2);
        if (describe(out, new Media[]{film,song,podcast}) != 8305) throw new AssertionError();
        if (describe(out, new Media[]{film,song,podcast,new AudioBook("Міські історії",1800)}) != 10105) {
            throw new AssertionError();
        }
    }

    static int describe(PrintWriter out, Media[] items) {
        int total = 0;
        for (Media item : items) {
            out.println(item.description() + " · " + item.durationSeconds() + " с");
            total = Math.addExact(total,item.durationSeconds());
        }
        out.println("Разом: " + total + " с");
        return total;
    }
}
