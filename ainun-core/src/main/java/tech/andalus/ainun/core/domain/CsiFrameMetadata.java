package tech.andalus.ainun.core.domain;

/** Immutable dimensions and RF metadata for a CSI capture. */
public record CsiFrameMetadata(
        int spatialStreams,
        int subcarriers,
        double centerFrequencyHz,
        double bandwidthHz,
        CsiSampleLayout sampleLayout) {

    public CsiFrameMetadata {
        if (spatialStreams <= 0 || subcarriers <= 0) {
            throw new IllegalArgumentException("CSI dimensions must be positive");
        }
        if (!Double.isFinite(centerFrequencyHz) || centerFrequencyHz <= 0.0) {
            throw new IllegalArgumentException("center frequency must be finite and positive");
        }
        if (!Double.isFinite(bandwidthHz) || bandwidthHz <= 0.0) {
            throw new IllegalArgumentException("bandwidth must be finite and positive");
        }
        if (sampleLayout == null) {
            throw new IllegalArgumentException("sample layout is required");
        }
        Math.multiplyExact(Math.multiplyExact(spatialStreams, subcarriers), 2);
    }

    /** Number of float values required by the declared interleaved complex layout. */
    public int requiredFloatCount() {
        return Math.multiplyExact(Math.multiplyExact(spatialStreams, subcarriers), 2);
    }
}
