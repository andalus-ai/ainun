package tech.andalus.ainun.core.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CalibrationReferenceTest {
    private final Instant start = Instant.parse("2026-01-01T00:00:00Z");
    private final Instant end = Instant.parse("2027-01-01T00:00:00Z");

    @Test
    void validityBoundsAreStartInclusiveAndEndExclusive() {
        CalibrationReference reference = new CalibrationReference(
                "cal-1", "v1", new SourceId("radio-1"), start,
                Optional.of(start), Optional.of(end), CalibrationStatus.VALID, "lab");

        assertTrue(reference.covers(start));
        assertTrue(reference.covers(end.minusNanos(1)));
        assertFalse(reference.covers(end));
        assertFalse(reference.covers(start.minusNanos(1)));
    }

    @Test
    void rejectsEmptyValidityIntervalAndMissingAuthority() {
        assertThrows(IllegalArgumentException.class, () -> new CalibrationReference(
                "cal-1", "v1", new SourceId("radio-1"), start,
                Optional.of(end), Optional.of(start), CalibrationStatus.VALID, "lab"));
        assertThrows(IllegalArgumentException.class, () -> new CalibrationReference(
                "cal-1", "v1", new SourceId("radio-1"), start,
                Optional.empty(), Optional.empty(), CalibrationStatus.VALID, " "));
    }
}
