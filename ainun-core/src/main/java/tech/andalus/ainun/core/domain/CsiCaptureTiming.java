package tech.andalus.ainun.core.domain;

import java.util.Objects;
import java.util.OptionalLong;

/**
 * Timing and sequence metadata associated with one captured CSI frame.
 *
 * <p>The sequence number is strictly increasing within the source stream and
 * clock-domain epoch. A source restart that resets either counter must use a
 * new clock-domain identity. The nominal interval is configuration metadata,
 * not a measurement of the observed capture cadence.</p>
 */
public record CsiCaptureTiming(
        CsiFrame frame,
        ClockDomainId clockDomainId,
        long sequenceNumber,
        OptionalLong nominalIntervalNanos) {

    public CsiCaptureTiming {
        Objects.requireNonNull(frame, "frame");
        Objects.requireNonNull(clockDomainId, "clockDomainId");
        Objects.requireNonNull(nominalIntervalNanos, "nominalIntervalNanos");
        if (sequenceNumber < 0) {
            throw new IllegalArgumentException("sequenceNumber must not be negative");
        }
        if (nominalIntervalNanos.isPresent() && nominalIntervalNanos.getAsLong() <= 0) {
            throw new IllegalArgumentException("nominal interval must be positive");
        }
    }

    /**
     * Describes the observed interval from an earlier frame in the same source
     * and clock epoch. Sequence gaps are reported, never interpolated.
     */
    public CsiCaptureInterval intervalSince(CsiCaptureTiming previous) {
        Objects.requireNonNull(previous, "previous");
        if (!frame.sourceId().equals(previous.frame.sourceId())) {
            throw new IllegalArgumentException("frames must belong to the same source");
        }
        if (!clockDomainId.equals(previous.clockDomainId)) {
            throw new IllegalArgumentException("frames must belong to the same clock domain");
        }
        if (sequenceNumber <= previous.sequenceNumber) {
            throw new IllegalArgumentException("sequence number must increase");
        }
        long elapsed = frame.monotonicTimeNanos() - previous.frame.monotonicTimeNanos();
        if (elapsed < 0) {
            throw new IllegalArgumentException("monotonic timestamp must not move backwards");
        }
        long sequenceAdvance = Math.subtractExact(sequenceNumber, previous.sequenceNumber);
        return new CsiCaptureInterval(elapsed, sequenceAdvance, nominalIntervalNanos);
    }
}
