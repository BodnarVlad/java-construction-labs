package app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

record Product(String sku, int quantity, BigDecimal price) {
    Product {
        if (sku.isBlank() || quantity <= 0 || price.signum() < 0) {
            throw new IllegalArgumentException("Потрібен артикул, кількість > 0 та ціна ≥ 0");
        }
    }
    BigDecimal value() { return price.multiply(BigDecimal.valueOf(quantity)); }
}

final class InvalidStockLineException extends Exception {
    InvalidStockLineException(String message) { super(message); }
    InvalidStockLineException(String message, Throwable cause) { super(message, cause); }
}

public final class Main {
    static Product parse(String line) throws InvalidStockLineException {
        String[] fields = line.split(";", -1);
        if (fields.length != 3) throw new InvalidStockLineException("Очікується артикул;кількість;ціна");
        try {
            return new Product(fields[0].strip(), Integer.parseInt(fields[1].strip()), new BigDecimal(fields[2].strip()));
        } catch (NumberFormatException error) {
            throw new InvalidStockLineException("Кількість або ціна має некоректний формат", error);
        } catch (IllegalArgumentException error) {
            throw new InvalidStockLineException(error.getMessage(), error);
        }
    }

    public static void main(String[] args) {
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        if (args.length != 2) { out.println("Вкажіть вхідний файл і файл звіту."); return; }
        Path source = Path.of(args[0]).toAbsolutePath().normalize();
        Path target = Path.of(args[1]).toAbsolutePath().normalize();
        try {
            if (source.equals(target) || (Files.exists(source) && Files.exists(target) && Files.isSameFile(source, target))) {
                out.println("Вхідний файл і звіт мають бути різними.");
                return;
            }
        } catch (IOException error) {
            out.println("Не вдалося перевірити шляхи файлів.");
            return;
        }
        int accepted = 0, rejected = 0, number = 0;
        BigDecimal total = BigDecimal.ZERO;
        try (BufferedReader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            String row;
            while ((row = reader.readLine()) != null) {
                number++;
                if (number == 1 && row.replace("\uFEFF", "").equals("артикул;кількість;ціна")) continue;
                try {
                    total = total.add(parse(row).value());
                    accepted++;
                } catch (InvalidStockLineException error) {
                    rejected++;
                    out.printf("Рядок %d: %s%n", number, error.getMessage());
                }
            }
        } catch (NoSuchFileException error) {
            out.println("Вхідний файл не знайдено.");
            return;
        } catch (IOException error) {
            out.println("Не вдалося прочитати вхідний файл.");
            return;
        }
        try (var report = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            report.write("Позицій: " + accepted + "\nВідхилено: " + rejected +
                         "\nЗагальна вартість: " + total.toPlainString() + "\n");
        } catch (IOException error) {
            out.println("Не вдалося записати звіт.");
            return;
        }
        out.println("Імпортовано: " + accepted + ", відхилено: " + rejected);
    }
}
