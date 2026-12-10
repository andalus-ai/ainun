package tech.andalus.ainun.core.domain;

/** Declares whether phase values have received a documented calibration treatment. */
public enum CsiPhaseSemantics {
    /** Device-native phase; hardware offsets and other impairments may remain. */
    DEVICE_NATIVE,
    /** Relative phase is usable only within the documented capture/source context. */
    RELATIVE_UNCALIBRATED,
    /** A documented calibration procedure has been applied. */
    CALIBRATED,
    /** Phase interpretation is not known. */
    UNKNOWN
}
