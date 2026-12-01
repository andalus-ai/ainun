# M1 domain contracts: CSI and spatial metadata

## Status

This document describes the first implemented M1 contract slice. It is a clean-room Ainun API design, not a claim that all RuView wire formats or hardware-specific CSI encodings have been verified. Upstream licensing and provenance review remains open.

## CSI frame model

A `CsiFrame` is one immutable capture from one logical source. It carries:

- a stable `FrameId` and `SourceId`;
- wall-clock capture time (`Instant`) for correlation and persistence;
- a non-negative monotonic clock reading in nanoseconds for ordering and interval calculations within the source clock's lifetime;
- `CsiFrameMetadata` with spatial-stream count, subcarrier count, center frequency, bandwidth and sample layout;
- finite, interleaved I/Q float samples.

### Sample indexing

The initial portable layout is `STREAM_MAJOR_INTERLEAVED_IQ`. For spatial stream `s` and subcarrier `k`, with `K` subcarriers:

- real/I index = `2 * (s * K + k)`;
- imaginary/Q index = `2 * (s * K + k) + 1`.

The buffer length is exactly `2 * spatialStreams * subcarriers`. Values are copied on construction and when exported. The API rejects non-finite samples, invalid dimensions, invalid RF metadata and mismatched buffer lengths.

This layout is an explicit initial contract, not a universal assumption about all Wi-Fi chipsets. Device adapters must normalize vendor-specific layouts at the boundary and must document any loss, scaling or quantization.

## Time semantics

Wall-clock time and monotonic time are intentionally separate:

- `capturedAt` is an absolute UTC-capable instant suitable for cross-system correlation; it can be adjusted by clock synchronization.
- `monotonicTimeNanos` is source-local and suitable for elapsed-time calculations. It must not be compared across unrelated clocks or assumed to survive process/device restarts.

Adapters should retain source clock identity and synchronization metadata when they become available in the acquisition layer.

## Spatial metadata

`CoordinateFrame` names a coordinate convention and makes axis handedness and length unit explicit. It does not perform transformations. Transformations, calibration and frame-graph ownership belong to later spatial modules, which must make transform direction and provenance explicit.

`Confidence` is a dimensionless value in [0, 1]. It is not a probability unless the producing algorithm documents calibration and probabilistic interpretation.

## Validation and failure behavior

- Null required values are rejected immediately.
- Blank identifiers are rejected; accepted identifiers are trimmed.
- Dimensions and RF quantities must be positive and finite.
- Integer buffer-size arithmetic uses checked multiplication to reject overflow.
- Index access outside declared stream/subcarrier dimensions fails with `IndexOutOfBoundsException`.
- CSI sample buffers are defensively copied.

## Deliberately deferred

- Vendor-specific packet formats, CSI scaling, phase offsets and antenna permutations.
- Sample-rate and timestamp synchronization contracts across devices.
- Calibration state and calibration provenance.
- Generic measurement/uncertainty algebra and coordinate transforms.
- Serialization format and schema-evolution policy.
- Capability/provider SPI and optional Aljabr/AQLI adapters.

These are deferred rather than guessed. Implement them only after evidence, consumer requirements and compatibility policy are established.
