package app;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

class Animal {
    public final String label = "Тварина";
    private final String name;

    Animal(String name, PrintWriter out) {
        this.name = name;
        out.println("1. Конструктор Animal: " + name);
    }

    String describe() { return name; }
}

final class Dog extends Animal {
    public final String label = "Собака";

    Dog(String name, PrintWriter out) {
        super(name, out);
        out.println("2. Конструктор Dog");
    }

    @Override String describe() { return super.describe() + " гавкає"; }
}

final class Cat extends Animal {
    public final String label = "Кіт";

    Cat(String name, PrintWriter out) {
        super(name, out);
        out.println("2. Конструктор Cat");
    }

    @Override String describe() { return super.describe() + " нявкає"; }
}

public final class Main {
    public static void main(String[] args) {
        var out = new PrintWriter(System.out,true,StandardCharsets.UTF_8);
        var dog = new Dog("Рекс", out);
        Animal animal = dog;
        Animal cat = new Cat("Мурчик", out);
        out.println("Animal.label: "+animal.label);
        out.println("Dog.label: "+dog.label);
        out.println("Animal.describe(): "+animal.describe());
        out.println("Інший Animal.describe(): "+cat.describe());
        if (!animal.label.equals("Тварина") || !dog.label.equals("Собака")
                || !animal.describe().equals("Рекс гавкає") || !cat.describe().equals("Мурчик нявкає")) {
            throw new AssertionError("Неочікувана поведінка");
        }
    }
}
