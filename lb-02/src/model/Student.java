package model;

import java.util.concurrent.atomic.AtomicInteger;

public final class Student {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private final int id;
    private final String name;
    private int grade;

    public Student(String name) {
        this(name, 0);
    }

    public Student(String name, int grade) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Ім’я обов’язкове.");
        checkGrade(grade);
        id = NEXT_ID.getAndIncrement();
        this.name = name.trim();
        this.grade = grade;
    }

    public int id() { return id; }
    public String name() { return name; }
    public int grade() { return grade; }

    void updateGrade(int newGrade) {
        checkGrade(newGrade);
        grade = newGrade;
    }

    private static void checkGrade(int grade) {
        if (grade < 0 || grade > 100) throw new IllegalArgumentException("Бал має бути від 0 до 100.");
    }
}
