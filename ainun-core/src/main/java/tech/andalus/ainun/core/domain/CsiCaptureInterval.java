package tech.andalus.ainun.core.domain;

import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalLong;

/**
 * Observed elapsed time between two source-local CSI captures.
 * Missing sequence values are counted but no synthetic frames are created.
 */
public record CsiCaptureInterval(
        long elapsedNanos,
        long sequenceAdvance,
        OptionalLong nominalIntervalNanos) {

    public CsiCaptureInterval {
        if (elapsedNanos < 0) {
            throw new IllegalArgumentException("elapsedNanos must not be negative");
        }
        if (sequenceAdvance <= 0) {
            throw new IllegalArgumentException("sequenceAdvance must be positive");
        }
        Objects.requireNonNull(nominalIntervalNanos, "nominalIntervalNanos");
        if (nominalIntervalNanos.isPresent() && nominalIntervalNanos.getAsLong() <= 0) {
            throw new IllegalArgumentException("nominal interval must be positive");
        }
    }

    /** Number of source sequence values absent between the two observed frames. */
    public long missingFrameCount() {
        return sequenceAdvance - 1;
    }

    /**
     * Average observed frame-sequence rate across this interval.
     * Empty when elapsed time is zero; this is not the RF sampling rate.
     */
    public OptionalDouble observedFrameRateHz() {
        if (elapsedNanos == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(sequenceAdvance * 1_000_000_000.0 / elapsedNanos);
    }

    /** Configured nominal rate, if supplied; not inferred from observations. */
    public OptionalDouble nominalFrameRateHz() {
        return nominalIntervalNanos.isPresent()
                ? OptionalDouble.of(1_000_000_000.0 / nominalIntervalNanos.getAsLong())
                : OptionalDouble.empty();
    }
}
