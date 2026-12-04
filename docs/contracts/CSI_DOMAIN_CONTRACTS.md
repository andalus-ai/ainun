# M1 domain contracts: CSI, sources, clocks and spatial metadata

## Status

This document describes the implemented M1 contract slices. They are clean-room Ainun API designs, not a claim that all RuView wire formats or hardware-specific CSI encodings have been verified. Upstream licensing and provenance review remains open.

## CSI frame model

A `CsiFrame` is one immutable capture from one logical source. It carries:

- a stable `FrameId` and `SourceId`;
- wall-clock capture time (`Instant`) for correlation and persistence;
- a non-negative monotonic clock reading in nanoseconds for ordering and interval calculations within the source clock's lifetime;
- `CsiFrameMetadata` with spatial-stream count, subcarrier count, center frequency, bandwidth and sample layout;
- finite, interleaved I/Q float samples.

### Sample indexing

The initial portable layout is `STREAM_MAJOR_INTERLEAVED_IQ`. For spatial stream `s) and subcarrier `k`, with `K` subcarriers:

- real/I index = `2 * (s * K + k)`;
- imaginary/Q index = `2 * (s * K + k) + 1`.

The buffer length is exactly `2 * spatialStreams * subcarriers`. Values are copied on construction and when exported. The API rejects non-finite samples, invalid dimensions, invalid RF metadata and mismatched buffer lengths.

This layout is an explicit initial contract, not a universal assumption about all Wi-Fi chipsets. Device adapters must normalize vendor-specific layouts at the boundary and must document any loss, scaling or quantization. The current frame contract does not yet standardize amplitude units or phase calibration; consumers must not assume cross-device comparability.

## Source identity and capabilities

`CsiSourceDescriptor` groups a stable `SourceId`, source clock metadata and declared `CsiSourceCapabilities`. It contains no vendor SDK types or device implementation.

Capabilities currently declare maximum spatial streams, maximum subcarriers, an optional-to-be-exhaustive list of known supported bandwidths (empty means not exhaustively declared), and whether wall-clock and monotonic timestamps are available. A declared maximum is a bound, not a promise that every dimension combination is supported.

The descriptor is descriptive metadata. It does not open a device, start capture, own a thread, or imply a transport or streaming API. Those lifecycle and backpressure contracts belong in a later acquisition module.

## Time and clock semantics

Wall-clock time and monotonic time are intentionally separate:

- `capturedAt` is an absolute UTC-capable instant suitable for cross-system correlation; it can be adjusted by clock synchronization.
- `monotonicTimeNanos` is source-local and suitable for elapsed-time calculations. It must not be compared across unrelated clocks or assumed to survive process/device restarts.
- `ClockDomainId` identifies the domain in which monotonic values are comparable. Reuse the same ID only while the source guarantees a common monotonic counter and epoch.
- `ClockMetadata` reports synchronization state, optional estimated uncertainty and, for holdover, the last synchronization instant.

Clock uncertainty is supplied by the adapter. Ainun does not infer it. A synchronized clock requires an uncertainty estimate; holdover additionally requires the last synchronization instant. Unknown and unsynchronized clocks do not fabricate an uncertainty value.

This contract does not yet define cross-source clock conversion, offset estimation, drift models or sampling-rate estimation. Monotonic values from different domains must never be directly subtracted.

## Spatial metadata

`CoordinateFrame` names a coordinate convention and makes axis handedness and length unit explicit. It does not perform transformations. Transformations, calibration and frame-graph ownership belong to later spatial modules, which must make transform direction and provenance explicit.

`Confidence` is a dimensionless value in [0, 1]. It is not a probability unless the producing algorithm documents calibration and probabilistic interpretation.

## Validation and failure behavior

- Null required values and null Optional containers are rejected immediately.
- Blank identifiers are rejected; accepted identifiers are trimmed.
- Dimensions, RF quantities and declared bandwidths must be positive and finite/in-range.
- Capability sets are defensively snapshotted.
- Synchronized/holdover clock states require the corresponding uncertainty metadata.
- Integer buffer-size arithmetic uses checked multiplication to reject overflow.
- Index access outside declared stream/subcarrier dimensions fails with `IndexOutOfBoundsException`.
- CSI sample buffers are defensively copied.

## Deliberately deferred

- Vendor-specific packet formats, CSI scaling, phase offsets and antenna permutations.
- Sampling-rate and capture-cadence semantics, including irregular packet timing.
- Cross-source clock conversion, drift estimation and synchronization protocol.
- Calibration state, calibration provenance and amplitude/phase normalization.
- Generic measurement/uncertainty algebra and coordinate transforms.
- Serialization format and schema-evolution policy.
- Acquisition lifecycle, streaming/backpressure and capability-provider SPI.
- Optional Aljabr/AQLI adapters.

These are deferred rather than guessed. Implement them only after evidence, consumer requirements and compatibility policy are established.
