package tech.andalus.ainun.core.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class CsiFrameTest {
    private final CsiFrameMetadata metadata =
            new CsiFrameMetadata(2, 2, 5_180_000_000.0, 20_000_000.0,
                    CsiSampleLayout.STREAM_MAJOR_INTERLEAVED_IQ);

    @Test
    void indexesStreamMajorInterleavedComplexSamples() {
        CsiFrame frame = frame(new float[] {1, 2, 3, 4, 5, 6, 7, 8});
        assertEquals(1.0f, frame.real(0, 0), 0.0f);
        assertEquals(2.0f, frame.imaginary(0, 0), 0.0f);
        assertEquals(3.0f, frame.real(0, 1), 0.0f);
        assertEquals(6.0f, frame.imaginary(1, 0), 0.0f);
        assertEquals(8.0f, frame.imaginary(1, 1), 0.0f);
    }

    @Test
    void defensivelyCopiesInputAndOutputBuffers() {
        float[] input = {1, 2, 3, 4, 5, 6, 7, 8};
        CsiFrame frame = frame(input);
        input[0] = 99;
        float[] output = frame.copyInterleavedIq();
        output[1] = 99;
        assertEquals(1.0f, frame.real(0, 0), 0.0f);
        assertEquals(2.0f, frame.imaginary(0, 0), 0.0f);
    }

    @Test
    void rejectsDimensionMismatchAndNonFiniteSamples() {
        assertThrows(IllegalArgumentException.class, () -> frame(new float[] {1, 2}));
        float[] invalid = {1, 2, 3, 4, 5, 6, 7, Float.NaN};
        assertThrows(IllegalArgumentException.class, () -> frame(invalid));
    }

    @Test
    void rejectsOutOfRangeIndexes() {
        CsiFrame frame = frame(new float[] {1, 2, 3, 4, 5, 6, 7, 8});
        assertThrows(IndexOutOfBoundsException.class, () -> frame.real(2, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> frame.imaginary(0, 2));
    }

    private CsiFrame frame(float[] samples) {
        return new CsiFrame(new FrameId("frame-1"), new SourceId("sensor-1"),
                Instant.parse("2026-12-01T00:00:00Z"), 42L, metadata, samples);
    }
}
