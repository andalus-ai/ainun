package tech.andalus.ainun.core.domain;

/** Physical ordering of complex CSI samples in a frame's interleaved float buffer. */
public enum CsiSampleLayout {
    /** [stream][subcarrier], with each complex value stored as I then Q. */
    STREAM_MAJOR_INTERLEAVED_IQ
}
