package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public final class CartItem {
    private static final AtomicLong NEXT_ID = new AtomicLong(1);

    private final long id;
    private final String name;
    private final BigDecimal price;
    private int quantity;

    public CartItem(String name, BigDecimal price) {
        this(name, price, 1);
    }

    public CartItem(String name, BigDecimal price, int quantity) {
        name = Objects.requireNonNull(name).strip();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Назва обов’язкова");
        }
        BigDecimal normalized = Objects.requireNonNull(price).setScale(2, RoundingMode.UNNECESSARY);
        if (normalized.signum() < 0) {
            throw new IllegalArgumentException("Ціна не може бути від’ємною");
        }
        changeQuantity(quantity);
        this.id = NEXT_ID.getAndIncrement();
        this.name = name;
        this.price = normalized;
    }

    public long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public BigDecimal price() {
        return price;
    }

    public int quantity() {
        return quantity;
    }

    void changeQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Кількість має бути додатною");
        }
        this.quantity = quantity;
    }

    BigDecimal subtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
