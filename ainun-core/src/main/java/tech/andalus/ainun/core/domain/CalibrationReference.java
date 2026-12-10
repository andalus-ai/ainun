package tech.andalus.ainun.core.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable reference to a source-specific calibration record.
 * Validity is an assertion from the calibration authority, not an Ainun inference.
 */
public record CalibrationReference(
        String calibrationId,
        String version,
        SourceId sourceId,
        Instant calibratedAt,
        Optional<Instant> validFrom,
        Optional<Instant> validUntil,
        CalibrationStatus status,
        String authority) {

    public CalibrationReference {
        calibrationId = required(calibrationId, "calibrationId");
        version = required(version, "version");
        Objects.requireNonNull(sourceId, "sourceId");
        Objects.requireNonNull(calibratedAt, "calibratedAt");
        Objects.requireNonNull(validFrom, "validFrom");
        Objects.requireNonNull(validUntil, "validUntil");
        Objects.requireNonNull(status, "status");
        authority = required(authority, "authority");
        if (validFrom.isPresent() && validUntil.isPresent()
                && !validFrom.get().isBefore(validUntil.get())) {
            throw new IllegalArgumentException("validFrom must be before validUntil");
        }
    }

    /** Checks declared time bounds only; status remains an independent authority assertion. */
    public boolean covers(Instant instant) {
        Objects.requireNonNull(instant, "instant");
        return validFrom.map(from -> !instant.isBefore(from)).orElse(true)
                && validUntil.map(until -> instant.isBefore(until)).orElse(true);
    }

    private static String required(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.trim();
    }
}
