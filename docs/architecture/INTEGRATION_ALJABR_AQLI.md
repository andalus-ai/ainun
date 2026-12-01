# Aljabr and AQLI integration

## Contract

Ainun is independently buildable and runnable. Aljabr and AQLI are optional libraries selected by deployment or application composition. Neither is a dependency of ainun-core.

## Aljabr

Use Aljabr for domain-neutral capabilities where its public API provides a suitable contract: general-purpose filters and transforms, reusable DSP and numerical kernels, statistics and tensor operations, and computational provider selection where applicable.

Keep Wi-Fi CSI interpretation, Fresnel-zone sensing, subcarrier selection policy, breathing estimation, and other sensing-specific semantics in Ainun. An algorithm may use Aljabr primitives without transferring ownership of its sensing semantics.

An Ainun-owned Aljabr adapter translates Ainun data contracts to Aljabr public APIs. It must not expose Aljabr implementation-provider types to Ainun consumers.

## AQLI

Use AQLI for model artifact loading and validation, inference execution and model lifecycle, runtime scheduling and batching, accelerator/provider selection, and serving facilities.

Ainun remains responsible for sensing-specific preprocessing, model input/output meaning, calibration, confidence interpretation, post-processing, and domain validation. An AQLI adapter should be narrow and capability-based.

## Integration modes

| Mode | Required dependencies | Expected behavior |
|---|---|---|
| Standalone | Ainun only | Portable baseline implementation |
| Aljabr | Ainun + Aljabr adapter | Delegate supported neutral computation |
| AQLI | Ainun + AQLI adapter | Delegate model execution |
| Combined | Ainun + both adapters | Compose computation and inference independently |

## Compatibility and failure behavior

- Detect capabilities at startup; do not assume every provider supports every operation.
- Fail fast for explicitly required capabilities; otherwise use a documented portable fallback.
- Do not silently change algorithm semantics when switching providers.
- Define numerical tolerances and deterministic behavior for delegated operations.
- Isolate optional dependencies so excluding one adapter does not break core class loading.
- Record provider identity/version in diagnostics and result provenance where relevant.

No dependency from Aljabr or AQLI to Ainun is permitted. Ainun core/domain modules must not depend on either library; only explicit Ainun adapter modules may depend on their public APIs.
