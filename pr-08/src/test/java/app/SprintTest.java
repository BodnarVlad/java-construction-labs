package app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class SprintTest {
    final Sprint sprint = new Sprint();

    @Test void acceptsWithinCapacity() { assertEquals(true, sprint.canAdd(5, 32)); }
    @Test void rejectsInvalidCurrent() { assertThrows(IllegalArgumentException.class, () -> sprint.canAdd(5, -1)); }
    @Test void rejectsOverCapacity() { assertEquals(false, sprint.canAdd(8, 37)); }

    @ParameterizedTest
    @CsvSource({"1,0,true", "13,26,true", "13,27,true", "13,28,false"})
    void checksBoundaries(int points, int current, boolean expected) {
        assertEquals(expected, sprint.canAdd(points, current));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 14})
    void rejectsInvalidEstimates(int points) {
        assertThrows(IllegalArgumentException.class, () -> sprint.canAdd(points, 0));
    }
}
