package ua.edu.duikt;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

import org.apache.commons.codec.digest.DigestUtils;

public final class Main {
    public static void main(String[] args) {
        var output = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        output.println("JVM: " + System.getProperty("java.version"));
        output.println("OS: " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")");

        String message = "Нотатка з лабораторії Java";
        output.println("Повідомлення: " + message);
        output.println("SHA-256: " + checksum(message));
        output.println("Перевірку тексту завершено.");
    }

    static String checksum(String message) {
        byte[] utf8 = message.getBytes(StandardCharsets.UTF_8);
        return DigestUtils.sha256Hex(utf8);
    }
}
