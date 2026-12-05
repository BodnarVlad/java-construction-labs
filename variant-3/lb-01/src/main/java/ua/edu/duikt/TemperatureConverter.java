package ua.edu.duikt;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

public final class TemperatureConverter {
    private enum Unit {
        CELSIUS("°C"), FAHRENHEIT("°F"), KELVIN("K");

        private final String symbol;

        Unit(String symbol) {
            this.symbol = symbol;
        }

        double toKelvin(double input) {
            return switch (this) {
                case CELSIUS -> input + 273.15;
                case FAHRENHEIT -> (input + 459.67) * 5 / 9;
                case KELVIN -> input;
            };
        }

        double fromKelvin(double kelvin) {
            return switch (this) {
                case CELSIUS -> kelvin - 273.15;
                case FAHRENHEIT -> kelvin * 9 / 5 - 459.67;
                case KELVIN -> kelvin;
            };
        }
    }

    private static Unit choose(Scanner input, PrintStream out, String prompt) {
        while (input.hasNext()) {
            if (input.hasNextInt()) {
                int choice = input.nextInt();
                if (choice == 0) {
                    return null;
                }
                if (choice >= 1 && choice <= Unit.values().length) {
                    return Unit.values()[choice - 1];
                }
            } else {
                input.next();
            }
            out.println("Помилка: введіть 1, 2, 3 або 0.");
            out.print(prompt);
        }
        return null;
    }

    private static Double readTemperature(Scanner input, PrintStream out, Unit unit) {
        while (input.hasNext()) {
            if (input.hasNextDouble()) {
                double kelvin = unit.toKelvin(input.nextDouble());
                if (Double.isFinite(kelvin) && kelvin >= 0) {
                    return kelvin;
                }
                out.println("Помилка: значення має бути скінченним і не нижчим за абсолютний нуль.");
            } else {
                if (input.next().equalsIgnoreCase("q")) {
                    return null;
                }
                out.println("Помилка: введіть число з десятковою крапкою.");
            }
            out.print("Значення (q для виходу): ");
        }
        return null;
    }

    public static void main(String[] args) {
        var out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        try (var input = new Scanner(System.in, StandardCharsets.UTF_8).useLocale(Locale.ROOT)) {
            while (true) {
                out.println("Температура: 1) °C  2) °F  3) K  0) Вихід");
                out.print("З одиниці: ");
                Unit source = choose(input, out, "З одиниці: ");
                if (source == null) {
                    break;
                }
                out.print("В одиницю: ");
                Unit target = choose(input, out, "В одиницю: ");
                if (target == null) {
                    break;
                }
                out.print("Значення (q для виходу): ");
                Double kelvin = readTemperature(input, out, source);
                if (kelvin == null) {
                    break;
                }
                double converted = target.fromKelvin(kelvin);
                if (Double.isFinite(converted)) {
                    out.printf(Locale.ROOT, "Результат: %.6f %s%n", converted, target.symbol);
                } else {
                    out.println("Помилка: результат виходить за межі діапазону double.");
                }
            }
        }
        out.println("Роботу завершено.");
    }
}
