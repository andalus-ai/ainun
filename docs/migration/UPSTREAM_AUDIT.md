# Upstream audit — initial findings

- Audit date: 2026-12-01
- Upstream: https://github.com/ruvnet/ruview
- Workspace: v2/Cargo.toml
- Workspace manifest blob: 9dca5351da3ebc852bfd26bc6e9013c8a124d9f1
- Status: partial source audit; not a complete license or feature audit

This document records observations from files inspected during M0. It is not a statement that the upstream project is fully audited or that any code has been ported.

## 1. Repository and provenance

The v2 workspace is substantially broader than a single Wi-Fi pose-estimation library. It contains sensing, signal processing, model inference, hardware bridges, servers, spatial/world-model components, tracking/fusion, evidence and policy components, and integrations. A direct one-Rust-crate-to-one-Java-module translation would reproduce upstream implementation boundaries rather than establish Ainun's own product architecture.

The workspace manifest sets its package license metadata to MIT OR Apache-2.0 and its repository metadata to https://github.com/ruvnet/wifi-densepose, while the repository root LICENSE file inspected is an MIT License. The root NOTICE says the repository is MIT OR Apache-2.0 and lists third-party vendored material; LICENSE-APACHE and LICENSE-MIT were not found at repository root in this audit. This is a provenance/licensing discrepancy that must be resolved with the upstream maintainers or authoritative release artifacts before copying code. Per-file headers, vendored sources, model weights, firmware patches and datasets need separate review. Do not infer a dual-license grant solely from Cargo metadata or NOTICE text.

The root NOTICE explicitly identifies a MediaTek mt76 CSI patch as BSD-3-Clause-Clear and says it retains its own license. Hardware and firmware material must therefore be audited independently from Rust crate source.

## 2. Core contracts

Inspected:
- v2/crates/wifi-densepose-core/src/lib.rs
- v2/crates/wifi-densepose-core/src/types.rs
- v2/crates/wifi-densepose-core/src/traits.rs
- v2/crates/wifi-densepose-core/Cargo.toml

Observed concepts include:
- CSI frame, metadata, antenna configuration, complex samples, frequency band, frame/device identifiers and timestamps;
- processed signal and feature types;
- pose estimates, person poses, keypoints and confidence;
- newer pose observation/refinement contracts with provenance, calibration/model references, coordinate-frame references, visibility and uncertainty;
- canonical frame serialization and witness hashing;
- signal processing, neural inference, persistence, pipeline, validation, reset and health abstractions.

Architecture finding: the Rust core currently combines sensing-domain data contracts with generic processing, model-runtime and storage traits. Ainun should separate these responsibilities. Keep CSI and pose semantics in Ainun; use AQLI for model lifecycle/inference; keep persistence behind Ainun application ports. A generic reusable canonical binary encoding or cryptographic primitive should be considered for Aljabr only after confirming it fits Aljabr's mission and has other consumers. Do not move pose-specific provenance semantics into Aljabr.

The current Rust CSI model uses complex-valued matrices with stream-major [spatial stream, subcarrier] dimensions and derives amplitude and phase. This dimensional contract, the meaning of spatial streams, and source metadata need explicit Java value types and validation rather than opaque arrays.

## 3. Signal processing

Inspected:
- v2/crates/wifi-densepose-signal/src/lib.rs
- v2/crates/wifi-densepose-signal/Cargo.toml
- upstream signal crate README

The crate exposes CSI preprocessing, phase sanitization, hardware normalization, feature extraction, motion detection, CIR, calibration, spectrogram, Fresnel, Hampel, subcarrier selection and body-velocity-profile components. The README identifies these research algorithms:
- Conjugate multiplication / SpotFi
- Hampel filter / WiGest
- Fresnel zone model / FarSense
- CSI spectrogram
- Subcarrier selection / WiDance
- Body velocity profile / Widar 3.0

It also reports amplitude, phase, correlation, Doppler and PSD features.

Architecture finding: keep sensing-specific algorithm choices, calibration policy and CSI feature semantics in Ainun. Extract only general filters, transforms, FFT/DSP kernels and statistical primitives to Aljabr. The Rust signal crate also depends on graph/attention/solver and temporal comparison crates; these dependencies need capability-by-capability review rather than automatic inclusion in Ainun.

The Rust signal manifest has an optional eigenvalue feature that pulls a BLAS/LAPACK backend, with platform-specific OpenBLAS configurations. Ainun's portable baseline must not require native BLAS. Any accelerated provider should be optional and benchmarked against a pure Java implementation.

## 4. Vital signs

Inspected:
- v2/crates/wifi-densepose-vitals/src/lib.rs
- v2/crates/wifi-densepose-vitals/Cargo.toml

The documented pipeline is:
1. EMA static-component suppression producing per-subcarrier residuals.
2. Breathing extraction using a 0.1–0.5 Hz bandpass and zero-crossing analysis.
3. Heart-rate extraction using a 0.8–2.0 Hz bandpass, autocorrelation peak detection and inter-subcarrier phase-coherence weighting.
4. Anomaly detection using z-scores and Welford running statistics.
5. Storage of readings with configurable retention.
6. Ground-truth evaluation using time alignment and agreement measures including MAE, RMSE, bias, Bland–Altman limits and percentage within tolerance.

These are reported upstream design details, not clinically validated claims. Ainun must document supported sampling conditions, calibration assumptions, motion artifacts, confidence, abstention, and validation population/device scope. Never label estimates as medical diagnosis or ground truth.

## 5. Physics-constrained pose assessment

Inspected:
- v2/crates/wifi-densepose-physics/src/lib.rs
- v2/crates/wifi-densepose-physics/Cargo.toml

The default feature is deterministic kinematic assessment. Optional features add dynamics (Rapier) and learned backends (Burn CPU/WGPU/CUDA). The crate describes bounded, provenance-preserving pose assessment/correction.

Architecture finding: pose constraints, skeleton semantics, correction authorization and uncertainty interpretation are Ainun domain behavior. General linear algebra and numerical primitives may use Aljabr. Learned execution belongs behind AQLI integration. Hard validation/provenance rules must not be bypassed by learned backends.

## 6. Neural inference and modality translation

Inspected:
- v2/crates/wifi-densepose-nn/src/lib.rs
- v2/crates/wifi-densepose-nn/Cargo.toml
- v2/crates/wifi-densepose-nn/README.md

The crate describes a DensePose head, CSI-to-visual feature modality translator, batching and model caching. Backends include ONNX Runtime (default), PyTorch/tch and Candle, with CUDA and TensorRT options. Its local Tensor/TensorShape abstraction overlaps with responsibilities that should be reviewed against Aljabr; model loading, backend lifecycle and inference scheduling overlap with AQLI.

Decision for Ainun:
- Do not reproduce a second generic tensor API in Ainun.
- Do not preserve a competing generic inference engine in Ainun core.
- Keep CSI preprocessing, modality translation semantics, DensePose output meaning and sensing-specific post-processing in Ainun.
- Delegate model loading/execution to AQLI through an optional adapter once its actual public APIs and supported model formats are verified.

## 7. DDD and product scope

The upstream DDD index lists bounded contexts for RuvSense, signal processing, training pipeline, hardware platform, sensing server, WiFi-Mat, CHCI and rvCSI. This confirms that the upstream repository contains several product directions and research areas, not all of which should automatically be part of Ainun's first release.

Ainun should prioritize the core CSI sensing path first. Disaster-response workflows, CHCI imaging, edge-agent/MCP integration, home automation, world-model/evidence/policy components and training orchestration should be evaluated as distinct product capabilities with explicit adoption criteria.

## 8. M0 blockers and next actions

1. Resolve the upstream license discrepancy and review per-directory/per-artifact licenses before porting code.
2. Pin an upstream commit SHA for the migration baseline; this audit used main and file blob SHAs, not a single pinned commit.
3. Inventory every crate selected for the initial product scope, not every workspace member indiscriminately.
4. Audit model architecture, preprocessing, output tensor shapes, weights, training provenance and redistribution rights.
5. Obtain representative recorded CSI datasets and document device/source metadata and consent/privacy constraints.
6. Write algorithm specifications and deterministic reference vectors for the first signal algorithms.
7. Verify Aljabr and AQLI current APIs before adding integration dependencies.
8. Define a small Ainun core API only after the CSI source-format inventory is complete.

## 9. Source references

- Workspace manifest: https://github.com/ruvnet/ruview/blob/main/v2/Cargo.toml
- Root license: https://github.com/ruvnet/ruview/blob/main/LICENSE
- Third-party notices: https://github.com/ruvnet/ruview/blob/main/NOTICE
- Core contracts: https://github.com/ruvnet/ruview/blob/main/v2/crates/wifi-densepose-core/src/lib.rs
- Core data types: https://github.com/ruvnet/ruview/blob/main/v2/crates/wifi-densepose-core/src/types.rs
- Core traits: https://github.com/ruvnet/ruview/blob/main/v2/crates/wifi-densepose-core/src/traits.rs
- Signal processing: https://github.com/ruvnet/ruview/blob/main/v2/crates/wifi-densepose-signal/src/lib.rs
- Vital signs: https://github.com/ruvnet/ruview/blob/main/v2/crates/wifi-densepose-vitals/src/lib.rs
- Physics constraints: https://github.com/ruvnet/ruview/blob/main/v2/crates/wifi-densepose-physics/src/lib.rs
- Neural inference: https://github.com/ruvnet/ruview/blob/main/v2/crates/wifi-densepose-nn/src/lib.rs
- Domain models index: https://github.com/ruvnet/ruview/blob/main/docs/ddd/README.md
