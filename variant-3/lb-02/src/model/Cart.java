package model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Cart {
    public record ItemView(long id, String name, BigDecimal price, int quantity) {}

    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public long add(String name, BigDecimal price) {
        return add(new CartItem(name, price));
    }

    public long add(String name, BigDecimal price, int quantity) {
        return add(new CartItem(name, price, quantity));
    }

    private long add(CartItem item) {
        items.put(item.id(), item);
        return item.id();
    }

    public void changeQuantity(long id, int quantity) {
        CartItem item = items.get(id);
        if (item == null) {
            throw new IllegalArgumentException("Невідома позиція");
        }
        item.changeQuantity(quantity);
    }

    public boolean remove(long id) {
        return items.remove(id) != null;
    }

    public BigDecimal total() {
        return items.values().stream().map(CartItem::subtotal)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public List<ItemView> contents() {
        return items.values().stream()
                .map(i -> new ItemView(i.id(), i.name(), i.price(), i.quantity()))
                .toList();
    }
}
