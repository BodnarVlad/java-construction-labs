package app;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

final class InvalidQuantityException extends Exception {
    InvalidQuantityException(String message) { super(message); }
    InvalidQuantityException(String message, Throwable cause) { super(message, cause); }
}

public final class Main {
    static String read(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    static int quantity(String data, boolean preserve) throws InvalidQuantityException {
        try {
            int count = Integer.parseInt(data);
            if (count <= 0) throw new NumberFormatException("Quantity must be positive");
            return count;
        } catch (NumberFormatException error) {
            if (preserve) throw new InvalidQuantityException("Некоректна кількість", error);
            throw new InvalidQuantityException(error.getMessage());
        }
    }

    public static void main(String[] args) throws IOException, InvalidQuantityException {
        if (args.length > 0 && args[0].equals("--unchecked")) {
            int divisor = Integer.parseInt("0");
            System.out.println(12 / divisor);
            return;
        }
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        Path root = Files.createTempDirectory(Path.of(".").toAbsolutePath(), "pr5-");
        Path actual = root.resolve("stock.txt"), missing = root.resolve("missing.txt");
        try (BufferedWriter writer = Files.newBufferedWriter(actual, StandardCharsets.UTF_8)) {
            writer.write("Кабель;12");
            long sizeBeforeClose = Files.size(actual);
            out.println("before close: " + sizeBeforeClose);
            if (sizeBeforeClose != 0) throw new AssertionError();
        }
        out.println("after close: " + Files.size(actual));
        int always = 0;
        for (Path path : List.of(actual, missing)) {
            try {
                out.println("UTF-8: " + read(path));
            } catch (IOException error) {
                out.println("checked: " + error.getClass().getSimpleName());
            } finally {
                always++;
                out.println("finally: " + always);
            }
        }
        String wrong = Files.readString(actual, Charset.forName("windows-1251"));
        out.println("wrong encoding: " + wrong);
        if (wrong.equals(read(actual)) || always != 2) throw new AssertionError();
        if (quantity("12", true) != 12) throw new AssertionError();
        for (boolean preserve : List.of(false, true)) {
            try {
                quantity("abc", preserve);
                throw new AssertionError();
            } catch (InvalidQuantityException error) {
                if ((error.getCause() != null) != preserve) throw new AssertionError();
                var lines = new StringWriter();
                error.printStackTrace(new PrintWriter(lines));
                out.println(lines);
            }
        }
    }
}
