package model;

public final class Account {
    private long balanceInCents;
    String owner;
    protected final int number;
    public final String currency;
    private static int created;

    public Account() {
        this("Без власника", 100, 0);
    }

    public Account(String owner, int number, long balanceInCents) {
        if (owner == null || owner.isBlank() || number <= 0) throw new IllegalArgumentException();
        this.owner = owner;
        this.number = number;
        this.balanceInCents = balanceInCents;
        this.currency = "UAH";
        created++;
    }

    public Account(Account original, int newNumber) {
        this(original.owner, newNumber, original.balanceInCents);
    }

    public long balanceInCents() { return balanceInCents; }
    public int number() { return number; }
    public static int count() { return created; }
}
