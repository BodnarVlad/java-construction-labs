package app;

public final class Sprint {
    public boolean canAdd(int points, int current) {
        if (points < 1 || points > 13 || current < 0) throw new IllegalArgumentException("Invalid points");
        return (long) points + current <= 40;
    }
}
