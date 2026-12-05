package app;

import model.PackageProbe;
import model.Product;

public final class Main {
    public static void main(String[] args) {
        Product first = new Product();
        Product second = new Product("Миска");
        Product third = new Product("Корм", 32500, 3, "Годівля");
        System.out.println(first);
        System.out.println(second);
        System.out.println(third);
        System.out.println("Доступ із model: " + PackageProbe.describe(third));
        System.out.println("Доступ із app: " + third.category);
        System.out.println("Спільний лічильник: " + Product.createdCount());
        final int example = third.id;
        System.out.println("Остаточне значення: " + example);
    }
}
