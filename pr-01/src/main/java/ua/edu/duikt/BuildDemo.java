package ua.edu.duikt;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import org.apache.commons.lang3.StringUtils;

public final class BuildDemo {
    public static void main(String[] args) {
        var console = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        console.println("JVM: " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
        console.println("OS: " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")");
        console.println("Reversed (Commons Lang): " + StringUtils.reverse("Utility"));
        greet(console);
    }

    static void greet(PrintWriter console) {
        console.println("Привіт зі збірки Java!");
    }
}
