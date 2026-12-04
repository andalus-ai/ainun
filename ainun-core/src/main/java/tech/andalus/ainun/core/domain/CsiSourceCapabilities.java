package tech.andalus.ainun.core.domain;

import java.util.Set;

/**
 * Declared acquisition limits and timestamp support for a CSI source.
 * An empty supported-bandwidth set means that the adapter has not declared
 * an exhaustive bandwidth list; it does not mean that no bandwidth is supported.
 */
public record CsiSourceCapabilities(
        int maximumSpatialStreams,
        int maximumSubcarriers,
        Set<Long> declaredSupportedBandwidthsHz,
        boolean wallClockTimestampsAvailable,
        boolean monotonicTimestampsAvailable) {

    public CsiSourceCapabilities {
        if (maximumSpatialStreams <= 0 || maximumSubcarriers <= 0) {
            throw new IllegalArgumentException("maximum CSI dimensions must be positive");
        }
        if (declaredSupportedBandwidthsHz == null) {
            throw new IllegalArgumentException("declaredSupportedBandwidthsHz is required");
        }
        declaredSupportedBandwidthsHz = Set.copyOf(declaredSupportedBandwidthsHz);
        if (declaredSupportedBandwidthsHz.stream().anyMatch(value -> value == null || value <= 0)) {
            throw new IllegalArgumentException("declared bandwidths must be positive");
        }
    }
}
