package tech.andalus.ainun.core.domain;

/** Synchronization quality reported by a source clock; not inferred by Ainun. */
public enum ClockSynchronizationState {
    SYNCHRONIZED,
    HOLDOVER,
    UNSYNCHRONIZED,
    UNKNOWN
}
