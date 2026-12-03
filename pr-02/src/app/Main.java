package app;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import model.Account;
import model.PackageProbe;

public final class Main {
    public static void main(String[] args) {
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        var empty = new Account();
        var initial = new Account("Олена", 202, 125_00);
        var copied = new Account(initial, 203);
        final int limit = 3;
        out.println(PackageProbe.read(initial));
        out.println("different package: public currency=" + initial.currency);
        out.println("constructors: account numbers=" + empty.number() + "," + initial.number() + "," + copied.number());
        out.println("balances in cents: " + empty.balanceInCents() + "," + initial.balanceInCents() + "," + copied.balanceInCents());
        out.println("static count=" + Account.count() + ", local final=" + limit);
    }
}
