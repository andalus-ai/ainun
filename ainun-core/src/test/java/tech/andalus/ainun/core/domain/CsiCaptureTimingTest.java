package tech.andalus.ainun.core.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.OptionalLong;
import org.junit.jupiter.api.Test;

class CsiCaptureTimingTest {
    private static final SourceId SOURCE = new SourceId("radio-1");
    private static final ClockDomainId CLOCK = new ClockDomainId("radio-1-boot-7");
    private static final Instant WALL_TIME = Instant.parse("2026-06-01T00:00:00Z");

    @Test
    void computesObservedIntervalAndReportsSequenceGapsWithoutInterpolation() {
        CsiCaptureTiming first = timing(10, 1_000_000_000L);
        CsiCaptureTiming next = timing(13, 1_300_000_000L);

        CsiCaptureInterval interval = next.intervalSince(first);

        assertEquals(300_000_000L, interval.elapsedNanos());
        assertEquals(3L, interval.sequenceAdvance());
        assertEquals(2L, interval.missingFrameCount());
        assertEquals(10.0, interval.observedFrameRateHz().orElseThrow(), 1e-9);
        assertEquals(10.0, interval.nominalFrameRateHz().orElseThrow(), 1e-9);
    }

    @Test
    void rejectsCrossSourceAndCrossClockComparisons() {
        CsiCaptureTiming first = timing(1, 100L);
        CsiCaptureTiming otherSource = new CsiCaptureTiming(
                frame(new SourceId("radio-2"), 200L), CLOCK, 2, OptionalLong.empty());
        CsiCaptureTiming otherClock = new CsiCaptureTiming(
                frame(SOURCE, 200L), new ClockDomainId("new-boot"), 2, OptionalLong.empty());

        assertThrows(IllegalArgumentException.class, () -> otherSource.intervalSince(first));
        assertThrows(IllegalArgumentException.class, () -> otherClock.intervalSince(first));
    }

    @Test
    void rejectsDuplicateOrReorderedSequenceAndBackwardsMonotonicTime() {
        CsiCaptureTiming first = timing(5, 500L);

        assertThrows(IllegalArgumentException.class, () -> timing(5, 600L).intervalSince(first));
        assertThrows(IllegalArgumentException.class, () -> timing(4, 600L).intervalSince(first));
        assertThrows(IllegalArgumentException.class, () -> timing(6, 400L).intervalSince(first));
    }

    @Test
    void distinguishesZeroElapsedTimeFromUnknownNominalCadence() {
        CsiCaptureTiming first = new CsiCaptureTiming(
                frame(SOURCE, 500L), CLOCK, 1, OptionalLong.empty());
        CsiCaptureTiming next = new CsiCaptureTiming(
                frame(SOURCE, 500L), CLOCK, 2, OptionalLong.empty());

        CsiCaptureInterval interval = next.intervalSince(first);

        assertTrue(interval.observedFrameRateHz().isEmpty());
        assertTrue(interval.nominalFrameRateHz().isEmpty());
        assertEquals(0L, interval.missingFrameCount());
    }

    @Test
    void validatesSequenceAndNominalInterval() {
        assertThrows(IllegalArgumentException.class, () -> new CsiCaptureTiming(
                frame(SOURCE, 100L), CLOCK, -1, OptionalLong.empty()));
        assertThrows(IllegalArgumentException.class, () -> new CsiCaptureTiming(
                frame(SOURCE, 100L), CLOCK, 0, OptionalLong.of(0)));
    }

    private static CsiCaptureTiming timing(long sequence, long monotonicNanos) {
        return new CsiCaptureTiming(frame(SOURCE, monotonicNanos), CLOCK,
                sequence, OptionalLong.of(100_000_000L));
    }

    private static CsiFrame frame(SourceId source, long monotonicNanos) {
        return new CsiFrame(new FrameId("frame-" + monotonicNanos + "-" + source.value()),
                source, WALL_TIME, monotonicNanos,
                new CsiFrameMetadata(1, 1, 5.18e9, 20e6,
                        CsiSampleLayout.STREAM_MAJOR_INTERLEAVED_IQ),
                new float[] {1.0f, 0.0f});
    }
}
