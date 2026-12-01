# Rust upstream to Ainun migration map

## Source and method

The initial source is ruvnet/ruview, especially its v2 Rust workspace. The workspace contains many crates and bounded contexts. The Java migration will preserve externally meaningful behavior and algorithms where justified, not Rust crate names or internal implementation structure.

See [UPSTREAM_AUDIT.md](UPSTREAM_AUDIT.md) for the initial source, architecture, dependency and licensing findings. The audit is partial: no code has been ported, no full workspace inventory is complete, and the upstream license discrepancy remains a blocker to copying source.

## Candidate mapping

| Upstream area / crate family | Ainun destination | Migration notes |
|---|---|---|
| wifi-densepose-core | ainun-core, ainun-csi, ainun-pose | Split CSI/pose domain types from generic inference and storage traits |
| wifi-densepose-signal | ainun-signal; neutral kernels may use Aljabr | Preserve algorithm semantics and reference vectors |
| wifi-densepose-physics | ainun-pose, ainun-spatial | Pose constraints, correction authorization and uncertainty are sensing-domain behavior |
| wifi-densepose-nn | ainun-pose plus optional ainun-aqli adapter | Ainun owns model semantics; AQLI owns execution |
| wifi-densepose-vitals | ainun-vitals | Preserve estimator assumptions, units, confidence and abstention behavior |
| wifi-densepose-hardware, wifiscan, mtk-bridge | ainun-hardware | Keep device-specific adapters isolated; retain firmware initially |
| sensing-server | ainun-server, ainun-pipeline | Separate transport from pipeline/domain |
| wifi-mat, pointcloud, tracking, fusion, twin | ainun-spatial, ainun-tracking | Audit overlapping semantics and product scope before module split |
| train and model-specific tooling | ainun-models or external tooling | Determine whether training is product scope or artifact preparation |
| MQTT, Home Assistant, Matter and device bridges | ainun-integrations | Optional adapters; no external protocol types in core |

## Known signal algorithms to validate

The upstream signal crate documentation describes conjugate multiplication (SpotFi), Hampel filtering (WiGest), Fresnel zone model (FarSense), CSI spectrogram generation, subcarrier selection (WiDance), and body velocity profile (Widar 3.0). It also describes phase sanitization, amplitude/phase/correlation/Doppler/PSD features and motion detection.

These are migration candidates, not a statement that Java equivalents already exist.

## Ownership decisions from initial audit

- CSI, pose, calibration and sensing provenance remain Ainun domain contracts.
- Generic DSP, transforms, numerical kernels and statistics are Aljabr candidates only where semantics are domain-neutral.
- Model loading, backend lifecycle, inference scheduling and serving belong to AQLI through an optional adapter.
- CSI-to-visual modality translation and sensing-specific output interpretation remain Ainun-owned.
- Persistence is an Ainun application port; it is not a reason to place a database abstraction in the sensing core.
- Physics-constrained pose assessment remains Ainun-owned; reusable linear algebra may use Aljabr.

## Required audit per candidate

Record source path, upstream commit, license and attribution obligations; algorithm paper/reference and exact variant; input layout, units, sampling assumptions, calibration and invalid-data behavior; output semantics, confidence and numerical tolerances; tests and dataset provenance; dependencies, native code, model weights and hardware requirements; Java destination and neutral Aljabr opportunities; differential test strategy and performance target.

## Migration gates

- No copy or port before license/provenance review.
- No algorithm declared equivalent without differential tests.
- No sensing accuracy claim based solely on synthetic data.
- Keep upstream firmware/device-critical components where Java offers no clear benefit.
- Track feature status as proposed, audited, implemented, parity-tested, or hardware-validated.
