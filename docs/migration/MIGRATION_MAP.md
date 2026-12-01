# Rust upstream to Ainun migration map

## Source and method

The initial source is ruvnet/ruview, especially its v2 Rust workspace. The workspace contains many crates and bounded contexts. The Java migration will preserve externally meaningful behavior and algorithms where justified, not Rust crate names or internal implementation structure.

Each candidate below is provisional until its source, tests, license, model artifacts, and runtime assumptions are audited.

## Candidate mapping

| Upstream area / crate family | Ainun destination | Migration notes |
|---|---|---|
| wifi-densepose-core | ainun-core, ainun-csi | Split generic domain contracts from CSI-specific types; replace broad inference trait with optional AQLI adapter |
| wifi-densepose-signal | ainun-signal; neutral kernels may use Aljabr | Preserve algorithm semantics and reference vectors |
| wifi-densepose-physics | ainun-signal, ainun-vitals | Keep sensing-domain physical models in Ainun |
| wifi-densepose-nn | ainun-pose plus optional ainun-aqli | Ainun owns model semantics; AQLI owns execution |
| wifi-densepose-vitals | ainun-vitals | Preserve estimator assumptions, units and confidence |
| wifi-densepose-hardware, wifiscan, mtk-bridge | ainun-hardware | Keep device-specific adapters isolated; retain firmware initially |
| sensing-server | ainun-server, ainun-pipeline | Separate transport from pipeline/domain |
| wifi-mat, pointcloud, tracking, fusion, twin | ainun-spatial, ainun-tracking | Audit overlapping semantics before module split |
| train and model-specific tooling | ainun-models or external tooling | Determine whether training is product scope or artifact preparation |
| MQTT, Home Assistant, Matter and device bridges | ainun-integrations | Optional adapters; no external protocol types in core |

## Known signal algorithms to validate

The upstream signal crate documentation describes conjugate multiplication (SpotFi), Hampel filtering (WiGest), Fresnel zone model (FarSense), CSI spectrogram generation, subcarrier selection (WiDance), and body velocity profile (Widar 3.0). It also describes phase sanitization, amplitude/phase/correlation/Doppler/PSD features and motion detection.

These are migration candidates, not a statement that Java equivalents already exist.

## Required audit per candidate

Record source path, upstream commit, license and attribution obligations; algorithm paper/reference and exact variant; input layout, units, sampling assumptions, calibration and invalid-data behavior; output semantics, confidence and numerical tolerances; tests and dataset provenance; dependencies, native code, model weights and hardware requirements; Java destination and neutral Aljabr opportunities; differential test strategy and performance target.

## Migration gates

- No copy or port before license/provenance review.
- No algorithm declared equivalent without differential tests.
- No sensing accuracy claim based solely on synthetic data.
- Keep upstream firmware/device-critical components where Java offers no clear benefit.
- Track feature status as proposed, audited, implemented, parity-tested, or hardware-validated.
