package model;

public final class PackageProbe {
    public static String read(Account account) {
        return "package=" + account.owner + ", protected=" + account.number + ", public=" + account.currency;
    }
}
