package tech.andalus.ainun.core.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Declares the interpretation and provenance of a normalized CSI representation.
 * This is metadata only; it does not perform numerical normalization.
 */
public record CsiNormalizationMetadata(
        String inputEncodingId,
        CsiAmplitudeSemantics amplitudeSemantics,
        CsiPhaseSemantics phaseSemantics,
        List<CsiTransformation> transformations,
        Optional<CalibrationReference> calibration) {

    public CsiNormalizationMetadata {
        if (inputEncodingId == null || inputEncodingId.isBlank()) {
            throw new IllegalArgumentException("inputEncodingId must not be blank");
        }
        inputEncodingId = inputEncodingId.trim();
        Objects.requireNonNull(amplitudeSemantics, "amplitudeSemantics");
        Objects.requireNonNull(phaseSemantics, "phaseSemantics");
        Objects.requireNonNull(transformations, "transformations");
        Objects.requireNonNull(calibration, "calibration");
        transformations = List.copyOf(transformations);
        for (int i = 0; i < transformations.size(); i++) {
            CsiTransformation current = Objects.requireNonNull(
                    transformations.get(i), "transformations[" + i + "]");
            if (i > 0 && current.appliedAt().isBefore(transformations.get(i - 1).appliedAt())) {
                throw new IllegalArgumentException("transformations must be ordered by appliedAt");
            }
        }
        if (phaseSemantics == CsiPhaseSemantics.CALIBRATED && calibration.isEmpty()) {
            throw new IllegalArgumentException("calibrated phase requires a calibration reference");
        }
    }
}
