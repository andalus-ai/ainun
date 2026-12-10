package tech.andalus.ainun.core.domain;

import java.util.Objects;

/**
 * A CSI frame paired with explicit sample semantics and transformation provenance.
 * The wrapped frame remains immutable; this type does not claim universal
 * cross-device comparability or apply any signal-processing operation.
 */
public record NormalizedCsiFrame(CsiFrame frame, CsiNormalizationMetadata normalization) {
    public NormalizedCsiFrame {
        Objects.requireNonNull(frame, "frame");
        Objects.requireNonNull(normalization, "normalization");
        normalization.calibration().ifPresent(reference -> {
            if (!reference.sourceId().equals(frame.sourceId())) {
                throw new IllegalArgumentException("calibration source must match CSI frame source");
            }
        });
    }
}
