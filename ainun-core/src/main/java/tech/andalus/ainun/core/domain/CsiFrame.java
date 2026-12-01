package tech.andalus.ainun.core.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable raw CSI capture.
 *
 * <p>Samples are stream-major and interleaved I/Q floats. For stream s and
 * subcarrier k, the real and imaginary values are at
 * {@code 2 * (s * subcarriers + k)} and the following index. The frame owns
 * a defensive copy of the supplied buffer.</p>
 */
public final class CsiFrame {
    private final FrameId frameId;
    private final SourceId sourceId;
    private final Instant capturedAt;
    private final long monotonicTimeNanos;
    private final CsiFrameMetadata metadata;
    private final float[] interleavedIq;

    public CsiFrame(
            FrameId frameId,
            SourceId sourceId,
            Instant capturedAt,
            long monotonicTimeNanos,
            CsiFrameMetadata metadata,
            float[] interleavedIq) {
        this.frameId = Objects.requireNonNull(frameId, "frameId");
        this.sourceId = Objects.requireNonNull(sourceId, "sourceId");
        this.capturedAt = Objects.requireNonNull(capturedAt, "capturedAt");
        if (monotonicTimeNanos < 0) {
            throw new IllegalArgumentException("monotonic time must not be negative");
        }
        this.monotonicTimeNanos = monotonicTimeNanos;
        this.metadata = Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(interleavedIq, "interleavedIq");
        if (interleavedIq.length != metadata.requiredFloatCount()) {
            throw new IllegalArgumentException("CSI buffer length does not match metadata dimensions");
        }
        for (float sample : interleavedIq) {
            if (!Float.isFinite(sample)) {
                throw new IllegalArgumentException("CSI samples must be finite");
            }
        }
        this.interleavedIq = interleavedIq.clone();
    }

    public FrameId frameId() { return frameId; }
    public SourceId sourceId() { return sourceId; }
    public Instant capturedAt() { return capturedAt; }
    /** Monotonic clock value from the capture source; not comparable across sources or process restarts. */
    public long monotonicTimeNanos() { return monotonicTimeNanos; }
    public CsiFrameMetadata metadata() { return metadata; }

    public float real(int spatialStream, int subcarrier) {
        return interleavedIq[index(spatialStream, subcarrier)];
    }

    public float imaginary(int spatialStream, int subcarrier) {
        return interleavedIq[index(spatialStream, subcarrier) + 1];
    }

    /** Returns a copy; callers cannot mutate the frame's stored samples. */
    public float[] copyInterleavedIq() {
        return interleavedIq.clone();
    }

    private int index(int spatialStream, int subcarrier) {
        if (spatialStream < 0 || spatialStream >= metadata.spatialStreams()) {
            throw new IndexOutOfBoundsException("spatial stream out of range: " + spatialStream);
        }
        if (subcarrier < 0 || subcarrier >= metadata.subcarriers()) {
            throw new IndexOutOfBoundsException("subcarrier out of range: " + subcarrier);
        }
        return 2 * (spatialStream * metadata.subcarriers() + subcarrier);
    }
}
