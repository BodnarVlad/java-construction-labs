package app;

import java.math.BigDecimal;
import model.Cart;

public final class Main {
    public static void main(String[] args) {
        Cart cart = new Cart();
        long kibble = cart.add("Корм", new BigDecimal("325.00"), 2);
        long bowl = cart.add("Миска", new BigDecimal("89.50"));
        assert kibble != bowl;
        assert cart.total().equals(new BigDecimal("739.50"));
        System.out.println("Початковий кошик: " + cart.contents());
        System.out.println("Початкова сума: " + cart.total());

        cart.changeQuantity(kibble, 1);
        assert cart.total().equals(new BigDecimal("414.50"));
        System.out.println("Сума після зміни кількості: " + cart.total());
        try {
            cart.add("Помилка", new BigDecimal("-0.01"));
            throw new AssertionError("Прийнято від’ємну ціну");
        } catch (IllegalArgumentException expected) {
            System.out.println(expected.getMessage());
        }
        try {
            cart.changeQuantity(kibble, 0);
            throw new AssertionError("Прийнято нульову кількість");
        } catch (IllegalArgumentException expected) {
            System.out.println(expected.getMessage());
        }
        try {
            cart.contents().clear();
            throw new AssertionError("Зовнішній код змінив список");
        } catch (UnsupportedOperationException expected) {
            System.out.println("Знімок кошика захищено від зміни.");
        }
        assert cart.total().equals(new BigDecimal("414.50"));
        assert cart.remove(bowl);
        assert cart.total().equals(new BigDecimal("325.00"));
        System.out.println("Сума після видалення: " + cart.total());
    }
}
