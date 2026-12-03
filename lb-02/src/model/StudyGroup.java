package model;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

public final class StudyGroup {
    public record StudentView(int id, String name, int grade) {}

    private final String name;
    private final List<Student> students = new ArrayList<>();

    public StudyGroup(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Назва групи обов’язкова.");
        this.name = name.trim();
    }

    public String name() { return name; }

    public void add(Student student) {
        if (student == null || students.stream().anyMatch(s -> s.id() == student.id())) {
            throw new IllegalArgumentException("Потрібен новий студент.");
        }
        students.add(student);
    }

    public void changeGrade(int id, int grade) {
        var student = students.stream().filter(s -> s.id() == id).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Студента не знайдено."));
        student.updateGrade(grade);
    }

    public List<StudentView> roster() {
        return students.stream().map(s -> new StudentView(s.id(), s.name(), s.grade())).toList();
    }

    public OptionalDouble average() {
        return students.stream().mapToInt(Student::grade).average();
    }
}
