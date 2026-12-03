package app;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import model.Student;
import model.StudyGroup;

public final class Main {
    public static void main(String[] args) {
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        var group = new StudyGroup("ТЦР-32");
        require(group.average().isEmpty());
        var olena = new Student("Олена", 84);
        var andriy = new Student("Андрій", 96);
        var maria = new Student("Марія");
        group.add(olena);
        group.add(andriy);
        group.add(maria);
        require(olena.id() != andriy.id() && andriy.id() != maria.id() && group.average().orElseThrow() == 60);
        out.println(group.name() + ": " + group.roster() + ", середній бал = 60");
        var snapshot = group.roster();
        group.changeGrade(maria.id(), 90);
        require(group.average().orElseThrow() == 90 && snapshot.get(2).grade() == 0);
        out.println("Після зміни оцінки: середній бал = 90. Знімок списку зберіг старий бал.");
        rejected(out, () -> group.roster().clear(), UnsupportedOperationException.class, "зміна списку ззовні");
        rejected(out, () -> group.changeGrade(olena.id(), 101), IllegalArgumentException.class, "бал 101");
        rejected(out, () -> group.add(olena), IllegalArgumentException.class, "повторний ID");
        rejected(out, () -> group.add(new Student(" ")), IllegalArgumentException.class, "порожнє ім’я");
        require(group.average().orElseThrow() == 90 && group.roster().size() == 3);
    }

    private static void rejected(PrintWriter out, Runnable attempt, Class<? extends RuntimeException> error,
                                 String description) {
        try { attempt.run(); }
        catch (RuntimeException actual) {
            if (!error.isInstance(actual)) throw actual;
            out.println("Відхилено: " + description);
            return;
        }
        throw new AssertionError(description);
    }

    private static void require(boolean condition) {
        if (!condition) throw new AssertionError("Порушено інваріант групи");
    }
}
