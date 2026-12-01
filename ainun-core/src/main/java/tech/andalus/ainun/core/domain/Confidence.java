package tech.andalus.ainun.core.domain;

/** Dimensionless confidence in the closed interval [0, 1]. */
public record Confidence(double value) {
    public Confidence {
        if (!Double.isFinite(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException("confidence must be finite and in [0, 1]");
        }
    }
}
