package tech.andalus.ainun.core.domain;

/** Declares the interpretation of complex CSI sample magnitude. */
public enum CsiAmplitudeSemantics {
    /** Values retain the source adapter's native scaling; cross-device comparison is unsafe. */
    DEVICE_NATIVE,
    /** Magnitude is represented on a documented linear, dimensionless scale. */
    LINEAR_UNITLESS,
    /** Magnitude is represented in decibels relative to a documented reference. */
    DECIBELS_RELATIVE,
    /** The adapter or transformation did not establish the amplitude interpretation. */
    UNKNOWN
}
