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
        Optional<String> amplitudeReference,
        CsiPhaseSemantics phaseSemantics,
        List<CsiTransformation> transformations,
        Optional<CalibrationReference> calibration) {

    public CsiNormalizationMetadata {
        if (inputEncodingId == null || inputEncodingId.isBlank()) {
            throw new IllegalArgumentException("inputEncodingId must not be blank");
        }
        inputEncodingId = inputEncodingId.trim();
        Objects.requireNonNull(amplitudeSemantics, "amplitudeSemantics");
        Objects.requireNonNull(amplitudeReference, "amplitudeReference");
        amplitudeReference = amplitudeReference.map(value -> {
            if (value.isBlank()) {
                throw new IllegalArgumentException("amplitudeReference must not be blank");
            }
            return value.trim();
        });
        if ((amplitudeSemantics == CsiAmplitudeSemantics.LINEAR_UNITLESS
                || amplitudeSemantics == CsiAmplitudeSemantics.DECIBELS_RELATIVE)
                && amplitudeReference.isEmpty()) {
            throw new IllegalArgumentException("relative amplitude semantics require an amplitude reference");
        }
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
