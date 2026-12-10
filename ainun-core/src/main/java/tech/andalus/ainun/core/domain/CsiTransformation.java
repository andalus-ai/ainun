package tech.andalus.ainun.core.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Provenance entry for one transformation applied to CSI data.
 * Parameters are represented by an optional stable digest, not opaque mutable objects.
 */
public record CsiTransformation(
        String transformationId,
        String name,
        String version,
        Instant appliedAt,
        Optional<String> parametersDigest) {

    public CsiTransformation {
        transformationId = required(transformationId, "transformationId");
        name = required(name, "name");
        version = required(version, "version");
        Objects.requireNonNull(appliedAt, "appliedAt");
        Objects.requireNonNull(parametersDigest, "parametersDigest");
        parametersDigest = parametersDigest.map(value -> required(value, "parametersDigest"));
    }

    private static String required(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.trim();
    }
}
