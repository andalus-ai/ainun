package tech.andalus.ainun.core.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CsiNormalizationMetadataTest {
    private final Instant capturedAt = Instant.parse("2026-06-01T00:00:00Z");
    private final SourceId sourceId = new SourceId("radio-1");

    @Test
    void snapshotsTransformationListAndRequiresCalibrationForCalibratedPhase() {
        List<CsiTransformation> steps = new ArrayList<>();
        steps.add(step("decode", capturedAt));
        CsiNormalizationMetadata metadata = new CsiNormalizationMetadata(
                "vendor-x/packed-iq-v2", CsiAmplitudeSemantics.DEVICE_NATIVE,
                Optional.empty(), CsiPhaseSemantics.RELATIVE_UNCALIBRATED, steps, Optional.empty());
        steps.clear();

        assertEquals(1, metadata.transformations().size());
        assertThrows(UnsupportedOperationException.class,
                () -> metadata.transformations().clear());
        assertThrows(IllegalArgumentException.class, () -> new CsiNormalizationMetadata(
                "vendor-x/packed-iq-v2", CsiAmplitudeSemantics.LINEAR_UNITLESS,
                Optional.of("rms-reference-v1"), CsiPhaseSemantics.CALIBRATED,
                List.of(), Optional.empty()));
    }

    @Test
    void relativeAmplitudeRequiresAnExplicitReference() {
        assertThrows(IllegalArgumentException.class, () -> new CsiNormalizationMetadata(
                "vendor-x/packed-iq-v2", CsiAmplitudeSemantics.DECIBELS_RELATIVE,
                Optional.empty(), CsiPhaseSemantics.UNKNOWN, List.of(), Optional.empty()));
    }

    @Test
    void transformationOrderMustBeChronological() {
        assertThrows(IllegalArgumentException.class, () -> new CsiNormalizationMetadata(
                "vendor-x/packed-iq-v2", CsiAmplitudeSemantics.UNKNOWN,
                Optional.empty(), CsiPhaseSemantics.UNKNOWN,
                List.of(step("later", capturedAt.plusSeconds(1)), step("earlier", capturedAt)),
                Optional.empty()));
    }

    @Test
    void normalizedFrameRequiresCalibrationToBelongToSameSource() {
        CalibrationReference calibration = new CalibrationReference(
                "cal-1", "v1", new SourceId("other-radio"), capturedAt,
                Optional.empty(), Optional.empty(), CalibrationStatus.VALID, "lab");
        CsiFrame frame = new CsiFrame(new FrameId("frame-1"), sourceId, capturedAt, 1L,
                new CsiFrameMetadata(1, 1, 5.18e9, 20e6, CsiSampleLayout.STREAM_MAJOR_INTERLEAVED_IQ),
                new float[] {1.0f, 0.0f});
        CsiNormalizationMetadata metadata = new CsiNormalizationMetadata(
                "vendor-x/packed-iq-v2", CsiAmplitudeSemantics.LINEAR_UNITLESS,
                Optional.of("rms-reference-v1"), CsiPhaseSemantics.CALIBRATED, List.of(),
                Optional.of(calibration));

        assertThrows(IllegalArgumentException.class, () -> new NormalizedCsiFrame(frame, metadata));
    }

    private static CsiTransformation step(String id, Instant at) {
        return new CsiTransformation(id, id, "1", at, Optional.empty());
    }
}
