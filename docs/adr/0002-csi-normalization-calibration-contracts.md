# ADR 0002: Preserve raw CSI and describe normalization provenance

- Status: Accepted
- Date: 2026-12-10
- Scope: `ainun-core` M1 domain contracts

## Context

CSI adapters receive device-specific encodings and may apply layout conversion, scaling, phase correction or calibration. The existing `CsiFrame` contract deliberately represents a raw capture with an explicit interleaved I/Q layout, but it does not claim amplitude units or calibrated phase. Mutating that contract or assigning generic units would silently overstate comparability.

## Decision

1. Keep `CsiFrame` as the immutable raw capture type and do not add mandatory normalization fields to its constructor.
2. Introduce `NormalizedCsiFrame` as a wrapper pairing a frame with explicit `CsiNormalizationMetadata`.
3. Require metadata to declare source encoding identity, amplitude semantics, an explicit reference for relative amplitude semantics, phase semantics, ordered transformation provenance and optional calibration reference.
4. Require a calibration reference when phase is declared calibrated, and require its source ID to match the wrapped frame.
5. Keep calibration authority status independent from time bounds. A historical frame retains the calibration reference actually used even if that reference later expires or is revoked.
6. Store transformation identity/version/time and an optional stable parameter digest rather than mutable parameter maps or implementation-library types.
7. Do not implement numerical normalization or calibration in this contract increment. Such algorithms require verified device-format specifications, recorded fixtures, documented units and differential validation.

## Consequences

- Raw capture compatibility is preserved.
- Consumers can distinguish device-native, unknown and explicitly interpreted amplitude/phase values.
- Calibration and transformation provenance become inspectable and immutable.
- The contracts do not prove physical calibration quality, traceability, uncertainty, or cross-device comparability.
- Aljabr remains an optional provider of domain-neutral numerical operations; Ainun retains CSI and calibration semantics. AQLI remains unrelated to this contract slice.
- Later work must define measurement uncertainty, calibration procedures, sampling cadence and serialization compatibility before implementing production normalization pipelines.

## Rejected alternatives

### Add units directly to CsiFrame

Rejected because raw device-native samples may not have a defensible common unit and the change would conflate acquisition with processing.

### Treat every normalized value as cross-device comparable

Rejected because linear or decibel representations can use different reference levels, antenna mappings, phase conventions and calibration states.

### Store arbitrary transformation parameter maps

Rejected because mutable or implementation-specific objects weaken immutability and create accidental API coupling. A stable digest is optional until canonical parameter encoding is specified.
