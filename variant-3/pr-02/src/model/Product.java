package model;

public final class Product {
    private String name;
    int quantity;
    protected long priceCents;
    public String category;

    private static int created;
    public final int id;

    public Product() {
        this("Невідомий товар");
    }

    public Product(String name) {
        this(name, 0, 0, "Інше");
    }

    public Product(String name, long priceCents, int quantity, String category) {
        this.name = name;
        this.quantity = quantity;
        this.priceCents = priceCents;
        this.category = category;
        this.id = ++created;
    }

    public static int createdCount() {
        return created;
    }

    @Override
    public String toString() {
        return "%d. %s: %d коп., %d шт., %s".formatted(id, name, priceCents, quantity, category);
    }
}
