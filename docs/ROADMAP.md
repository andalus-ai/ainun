# Ainun roadmap

This roadmap is evidence-driven. A phase is complete only when its exit criteria are met; the presence of a module or document is not proof of feature implementation.

## M0 — architecture and migration foundation
- [x] Establish standalone product identity and ownership boundaries.
- [x] Define optional Aljabr/AQLI integration policy.
- [x] Establish initial Maven reactor and Java baseline.
- [ ] Complete upstream crate/source inventory with pinned commit references.
- [ ] Audit upstream licenses, notices, model weights, datasets and attribution.
- [ ] Produce algorithm-by-algorithm behavior and validation specifications.
- [ ] Agree on Java API conventions, error model, units, time and coordinate semantics.
- [ ] Validate the scaffold in CI.

Exit: reviewed architecture, dependency map, provenance inventory, prioritized migration backlog, and green baseline build.

## M1 — Java domain foundation
- [x] Define stable source/frame identifiers and bounded confidence value.
- [x] Define initial coordinate-frame convention and explicit length units.
- [x] Define immutable CSI frame metadata and stream-major interleaved I/Q buffer contract.
- [x] Add deterministic tests for indexing, defensive copying, invalid values and dimension mismatch.
- [x] Define source identity, declared CSI capabilities and clock-domain metadata.
- [x] Define clock synchronization state and explicit uncertainty requirements.
- [x] Define metadata contracts for raw-vs-normalized CSI amplitude and phase semantics.
- [x] Define source-specific calibration references, authority status and validity bounds.
- [x] Define immutable transformation provenance and a normalized-frame wrapper without changing raw CsiFrame.
- [x] Define source-local capture sequence, nominal cadence metadata and observed interval/gap contracts.
- [ ] Verify supported upstream/device CSI layouts and normalization requirements.
- [ ] Define cross-source clock conversion and drift estimation.
- [ ] Define measurement uncertainty propagation and calibration procedure requirements.
- [ ] Define serialization format and schema-evolution compatibility policy.
- [ ] Define acquisition lifecycle, streaming/backpressure and capability/provider contracts.
- [ ] Add API compatibility checks and integration fixtures.

Exit: stable public contracts with no hardware, transport, Aljabr or AQLI dependency in core, supported by compatibility tests and verified device-format specifications.

## M2 — signal-processing foundation
- [ ] Specify the signal algorithms and reference vectors.
- [ ] Identify domain-neutral operations suitable for Aljabr.
- [ ] Implement portable Java baseline algorithms.
- [ ] Add optional Aljabr adapter only after API compatibility is verified.
- [ ] Add differential tests and benchmarks.

Exit: documented numerical behavior and reproducible equivalence evidence for selected algorithms.

## M3 — AI runtime integration
- [ ] Inventory model architectures, formats, preprocessing and model artifacts.
- [ ] Define Ainun model-input/output semantics.
- [ ] Add optional AQLI adapter against verified AQLI public APIs.
- [ ] Test model lifecycle, cancellation, scheduling and failure behavior.

Exit: at least one validated model pipeline with standalone and AQLI-backed execution paths where feasible.

## M4 — core sensing
- [ ] CSI ingestion and normalization algorithms.
- [ ] Presence and motion detection.
- [ ] Breathing and heart-rate estimators.
- [ ] Calibration procedures, confidence and invalid-data handling.

Exit: reproducible datasets and end-to-end tests; no unsupported accuracy claims.

## M5 — spatial intelligence
- [ ] Pose estimation.
- [ ] Temporal tracking and association.
- [ ] Spatial fusion, coordinate frames and uncertainty.
- [ ] Environment/world representation where supported by upstream evidence.

Exit: validated spatial pipeline with explicit confidence and provenance.

## M6 — product platform
- [ ] Hardware adapters and device lifecycle.
- [ ] Streaming API and service hosting.
- [ ] Storage, retention and privacy controls.
- [ ] MQTT and home automation integrations.
- [ ] CLI, observability and deployment packaging.

Exit: deployable product with bounded resource use, documented operations and security review.

## M7 — validation and release
- [ ] Differential and regression suites.
- [ ] Performance and memory profiles on representative hardware.
- [ ] Hardware-in-the-loop validation.
- [ ] Compatibility, security, privacy and release documentation.

Exit: release criteria met for explicitly listed supported devices and capabilities.
