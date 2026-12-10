package tech.andalus.ainun.core.domain;

/** Lifecycle state asserted by the calibration authority. */
public enum CalibrationStatus {
    VALID,
    EXPIRED,
    REVOKED,
    UNKNOWN
}
