# M1 domain contracts: CSI, sources, clocks and spatial metadata

## Status
This document describes implemented M1 contract slices. These are clean-room Ainun API designs, not a claim that all RuView wire formats or hardware-specific CSI encodings have been verified. Upstream licensing and provenance review remains open.

## CSI frame model
A `CsiFrame` is one immutable raw capture from one logical source. It carries:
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

This layout is an explicit initial contract, not a universal assumption about all Wi-Fi chipsets. Device adapters must normalize vendor-specific layouts at the boundary and document any loss, scaling or quantization. The raw frame contract does not standardize amplitude units or phase calibration; consumers must not assume cross-device comparability.

## Raw and normalized CSI
`CsiFrame` remains the raw, immutable capture contract. Its shape and constructor are intentionally unchanged.

`NormalizedCsiFrame` pairs a frame with `CsiNormalizationMetadata`; it does not modify samples or execute an algorithm. The metadata declares:
- an opaque `inputEncodingId` identifying the adapter's source encoding/version;
- amplitude interpretation: `DEVICE_NATIVE`, `LINEAR_UNITLESS`, `DECIBELS_RELATIVE`, or `UNKNOWN`;
- an explicit `amplitudeReference` for relative linear or decibel values (for example, a named normalization denominator or reference level);
- phase interpretation: `DEVICE_NATIVE`, `RELATIVE_UNCALIBRATED`, `CALIBRATED`, or `UNKNOWN`;
- an immutable, chronologically ordered transformation list;
- an optional source-specific calibration reference.

Relative linear and decibel amplitude semantics require a non-blank reference identifier. This identifier names the reference convention; it does not itself define a physical unit or guarantee that two sources use equivalent references. A consumer must inspect the source, reference convention and provenance before comparing measurements. Device-native and unknown values remain explicitly non-portable.

A calibrated phase declaration requires a calibration reference. If present, that reference must identify the same source as the wrapped frame. The API does not silently require that a calibration be current: historical captures must retain the reference that was used, even if it is now expired or revoked.

## Calibration reference
`CalibrationReference` identifies a calibration record by ID, version, source, calibration instant, authority, status and optional validity bounds. Validity uses a start-inclusive, end-exclusive interval. `covers(instant)` checks only those declared time bounds; it does not override `status` or independently certify calibration quality.

The authority's status (`VALID`, `EXPIRED`, `REVOKED`, `UNKNOWN`) is kept separate from the time interval. Ainun does not infer calibration expiry, quality, traceability or uncertainty. Those require a later calibration procedure and measurement-uncertainty specification.

## Transformation provenance
Each `CsiTransformation` records a stable transformation ID, name, version, application instant and optional stable parameter digest. The digest can identify canonicalized parameters without retaining mutable parameter maps or leaking implementation types into core contracts. Transformation entries must be ordered by application time.

This contract does not prescribe a hashing algorithm or canonical parameter encoding; producers must document those choices before digests can be compared across implementations.

## Source identity and capabilities
`CsiSourceDescriptor` groups a stable `SourceId`, source clock metadata and declared `CsiSourceCapabilities`. It contains no vendor SDK types or device implementation.

Capabilities currently declare maximum spatial streams, maximum subcarriers, an optional-to-be-exhaustive list of known supported bandwidths (empty means not exhaustively declared), and whether wall-clock and monotonic timestamps are available. A declared maximum is a bound, not a promise that every dimension combination is supported.

The descriptor is descriptive metadata. It does not open a device, start capture, own a thread, or imply a transport or streaming API. Those lifecycle and backpressure contracts belong in a later acquisition module.

## Time, clocks and capture cadence
Wall-clock time and monotonic time are intentionally separate:
- `capturedAt` is an absolute instant suitable for cross-system correlation; it can be adjusted by clock synchronization.
- `monotonicTimeNanos` is source-local and suitable for elapsed-time calculations. It must not be compared across unrelated clocks or assumed to survive process/device restarts.
- `ClockDomainId` identifies the domain in which monotonic values are comparable. Reuse the same ID only while the source guarantees a common monotonic counter and epoch.
- `ClockMetadata` reports synchronization state, optional estimated uncertainty and, for holdover, the last synchronization instant.

Clock uncertainty is supplied by the adapter. Ainun does not infer it. A synchronized clock requires an uncertainty estimate; holdover additionally requires the last synchronization instant. Unknown and unsynchronized clocks do not fabricate an uncertainty value.

### Capture sequence and observed cadence
`CsiCaptureTiming` associates a `CsiFrame` with a source-local `ClockDomainId`, a non-negative sequence number, and an optional nominal interval in nanoseconds. Sequence numbers must increase for every captured frame within that source/clock epoch. If the source restarts and resets its sequence or monotonic counter, the adapter must issue a new clock-domain identity.

The nominal interval is configuration/adapter metadata; it is not an observed measurement and does not imply that all intervals will match it. The nominal frame rate is its reciprocal when supplied. It is not the RF sampling rate, subcarrier spacing, or any per-frame sample rate.

`intervalSince(previous)` is valid only for frames from the same source and clock domain with strictly increasing sequence numbers and non-decreasing monotonic timestamps. It returns:
- observed elapsed monotonic nanoseconds;
- sequence advance;
- missing sequence value count (sequence advance minus one);
- optional nominal interval.

The observed average frame rate is sequence advance divided by observed elapsed seconds. It is undefined when elapsed time is zero. A sequence gap is reported as missing data; Ainun does not synthesize, interpolate or time-fill missing frames. Duplicate/reordered sequence values, source mismatch, clock-domain mismatch and backwards monotonic timestamps are rejected.

This is a per-pair timing contract, not a streaming scheduler or sampling-rate estimator. It does not infer cadence from wall-clock timestamps or compare unrelated monotonic clocks. It also does not prove that a source sequence counter is contiguous; adapters must document that guarantee before consumers interpret gaps as lost captures.

This contract does not yet define cross-source clock conversion, offset estimation, drift models or RF sampling-rate estimation. Monotonic values from different domains must never be directly subtracted.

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
- CSI sample buffers and transformation lists are defensively copied.
- Calibration intervals must be non-empty; calibration source must match its normalized frame.
- Calibrated phase and relative amplitude semantics require their explicit references.
- Transformation provenance must be chronological.
- Capture sequence numbers are non-negative and strictly increase within a compared pair; nominal intervals must be positive.
- Capture interval comparisons require matching source and clock domain, and reject monotonic time regression.
- Missing sequence values are counted; no missing frames are synthesized.

## Deliberately deferred
- Verified vendor packet formats, CSI scaling, phase offsets and antenna permutations.
- Actual CSI normalization, phase correction and calibration algorithms.
- Calibration procedures, traceability, uncertainty propagation and quality evaluation.
- Cross-source clock conversion, drift estimation and synchronization protocol.
- RF sampling-rate semantics, packet batching and device-specific cadence guarantees.
- Generic measurement/uncertainty algebra and coordinate transforms.
- Serialization format and schema-evolution policy.
- Acquisition lifecycle, streaming/backpressure and capability-provider SPI.
- Optional Aljabr/AQLI adapters.

These are deferred rather than guessed. Implement them only after evidence, consumer requirements and compatibility policy are established.
