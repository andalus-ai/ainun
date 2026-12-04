package tech.andalus.ainun.core.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Describes the clock used by one source. Uncertainty is an estimate supplied
 * by the adapter, not a guarantee or an Ainun-computed measurement.
 */
public record ClockMetadata(
        ClockDomainId domainId,
        ClockSynchronizationState synchronizationState,
        Optional<Duration> estimatedUncertainty,
        Optional<Instant> lastSynchronizationAt) {

    public ClockMetadata {
        Objects.requireNonNull(domainId, "domainId");
        Objects.requireNonNull(synchronizationState, "synchronizationState");
        estimatedUncertainty = Objects.requireNonNull(estimatedUncertainty, "estimatedUncertainty");
        lastSynchronizationAt = Objects.requireNonNull(lastSynchronizationAt, "lastSynchronizationAt");

        estimatedUncertainty.ifPresent(value -> {
            if (value.isNegative()) {
                throw new IllegalArgumentException("clock uncertainty must not be negative");
            }
        });

        if ((synchronizationState == ClockSynchronizationState.SYNCHRONIZED
                || synchronizationState == ClockSynchronizationState.HOLDOVER)
                && estimatedUncertainty.isEmpty()) {
            throw new IllegalArgumentException("synchronized and holdover clocks require an uncertainty estimate");
        }
        if (synchronizationState == ClockSynchronizationState.HOLDOVER
                && lastSynchronizationAt.isEmpty()) {
            throw new IllegalArgumentException("holdover clocks require the last synchronization instant");
        }
    }
}
