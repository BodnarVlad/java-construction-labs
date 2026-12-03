package ua.edu.duikt;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;
import org.apache.commons.lang3.StringUtils;

public final class MassConverter {
    private enum Unit {
        MG("mg", "0.000001"), G("g", "0.001"), KG("kg", "1"),
        TONNE("t", "1000"), LB("lb", "0.45359237");

        final String symbol;
        final BigDecimal kilograms;

        Unit(String symbol, String kilograms) {
            this.symbol = symbol;
            this.kilograms = new BigDecimal(kilograms);
        }

        static Unit read(String input) {
            for (var unit : values()) if (unit.symbol.equalsIgnoreCase(input)) return unit;
            return null;
        }
    }

    public static void main(String[] args) {
        var scanner = new Scanner(System.in, StandardCharsets.UTF_8).useLocale(Locale.ROOT);
        var console = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        console.println("Конвертер маси (варіант №2)");
        while (true) {
            String action = read(scanner, console, "1 — конвертувати, 0 — вийти");
            if (action == null || action.equals("0")) break;
            if (!action.equals("1")) {
                console.println("Невідома команда. Введіть 1 або 0.");
                continue;
            }
            String input = read(scanner, console, "Невід’ємна маса (для виходу введіть q):");
            if (stop(input)) break;
            BigDecimal mass = number(input);
            if (mass == null) {
                console.println("Введіть невід’ємне скінченне число.");
                continue;
            }
            String fromInput = read(scanner, console, "З одиниці (mg, g, kg, t, lb):");
            if (stop(fromInput)) break;
            Unit from = Unit.read(fromInput);
            if (from == null) {
                console.println("Невідома одиниця вимірювання.");
                continue;
            }
            String toInput = read(scanner, console, "В одиницю (mg, g, kg, t, lb):");
            if (stop(toInput)) break;
            Unit to = Unit.read(toInput);
            if (to == null) {
                console.println("Невідома одиниця вимірювання.");
                continue;
            }
            BigDecimal result = mass.multiply(from.kilograms).divide(to.kilograms, MathContext.DECIMAL64);
            console.printf("%s %s = %s %s%n", mass.stripTrailingZeros().toPlainString(), from.symbol,
                           result.stripTrailingZeros().toPlainString(), to.symbol);
            console.flush();
        }
        console.println("Вихід. Дякуємо за використання!");
    }

    private static String read(Scanner scanner, PrintWriter output, String prompt) {
        output.println(prompt);
        return scanner.hasNextLine() ? StringUtils.trim(scanner.nextLine()) : null;
    }

    private static boolean stop(String input) {
        return input == null || input.equalsIgnoreCase("q");
    }

    private static BigDecimal number(String input) {
        String normalized = input.replace(',', '.');
        if (!normalized.matches("(?:[0-9]{1,18}(?:\\.[0-9]{1,12})?|\\.[0-9]{1,12})")) return null;
        try (var validation = new Scanner(normalized).useLocale(Locale.ROOT)) {
            return validation.hasNextBigDecimal() ? validation.nextBigDecimal() : null;
        }
    }
}
