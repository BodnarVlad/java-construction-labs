package app;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ua.vendor.issues.Vendor;
import static org.junit.jupiter.api.Assertions.*;

class OverdueAcceptanceTest {
    private static final int BUILD = Integer.getInteger("build", 1);
    private static final Instant MONDAY = Instant.parse("2026-11-16T10:00:00Z");
    private static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");

    @ParameterizedTest(name = "{0}: {3}")
    @CsvSource({
        "finishedOld,2026-11-01,true,ON_TRACK",
        "today,2026-11-16,false,ON_TRACK",
        "future,2026-11-17,false,ON_TRACK",
        "sundayDeadline,2026-11-15,false,OVERDUE",
        "fridayDeadline,2026-11-13,false,OVERDUE",
        "thursdayDeadline,2026-11-12,false,ESCALATE",
        "olderDeadline,2026-11-11,false,ESCALATE"
    })
    void classifies(String scenario, String deadline, boolean done, String expected) {
        var policy = Vendor.build(BUILD, Clock.fixed(MONDAY, KYIV));
        assertEquals(expected, policy.check(LocalDate.parse(deadline), done).name(), scenario);
    }

    @Test void rejectsMissingDeadlineEvenWhenDone() {
        var policy = Vendor.build(BUILD, Clock.fixed(MONDAY, KYIV));
        assertThrows(IllegalArgumentException.class, () -> policy.check(null, true));
    }

    @Test void followsKyivDateAtMidnight() {
        var utc = Clock.fixed(Instant.parse("2026-11-15T22:30:00Z"), ZoneOffset.UTC);
        assertEquals("OVERDUE", Vendor.build(BUILD, utc).check(LocalDate.parse("2026-11-15"), false).name());
    }

    @Test void saturdayAddsNoWorkingDay() {
        var saturday = Clock.fixed(Instant.parse("2026-11-14T10:00:00Z"), KYIV);
        assertEquals("OVERDUE", Vendor.build(BUILD, saturday).check(LocalDate.parse("2026-11-13"), false).name());
    }
}
