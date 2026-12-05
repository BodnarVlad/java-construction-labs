package model;

public final class PackageProbe {
    public static String describe(Product product) {
        return "%d шт., %d коп., %s".formatted(product.quantity, product.priceCents, product.category);
    }
}
