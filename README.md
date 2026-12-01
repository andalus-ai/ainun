# Ainun

**Ainun** is an independent, Java-first sensing platform for Wi-Fi Channel State Information (CSI), presence and motion detection, vital-sign estimation, pose and tracking, and spatial intelligence.

Ainun is a standalone product. It can run with its own implementations, integrate with [Aljabr](https://github.com/andalus-ai/aljabr) for reusable mathematical and signal-processing capabilities, integrate with [AQLI](https://github.com/andalus-ai/aqli) for model execution and inference, or use both together. Neither library is required to understand, build, or use Ainun's core domain contracts.

## Product boundaries

- **Ainun owns sensing:** CSI acquisition and interpretation, sensing-specific algorithms, calibration, presence, motion, vital signs, pose, tracking, spatial models, pipelines, and product APIs.
- **Aljabr owns reusable computation:** general-purpose DSP, numerical methods, statistics, tensor operations, and computational provider contracts. Ainun-specific sensing semantics do not move into Aljabr.
- **AQLI owns AI runtime:** model loading, inference execution, lifecycle, scheduling, and serving. Ainun owns the sensing meaning of model inputs and outputs.
- **Hardware and integrations remain adapters:** device protocols and external systems must not leak into the domain core.

## Design principles

1. Standalone-first; integrations are optional and replaceable.
2. Domain ownership before code reuse: share only genuinely neutral capabilities.
3. Stable APIs and narrow ports; provider implementations stay behind adapters.
4. Streaming, bounded-memory processing, backpressure, and explicit timing semantics.
5. Deterministic tests and numerical reference vectors for signal algorithms.
6. Privacy, data minimization, uncertainty, and safety are first-class concerns.
7. No mandatory native, GPU, cloud, or vendor-specific runtime.

## Repository status

The project is in **M0 — architecture and migration foundation**. The initial repository scaffold is not a claim of feature parity with the Rust upstream. The upstream [RuView project](https://github.com/ruvnet/ruview) is treated as a source of research, behavior, algorithms, and migration candidates—not as a specification to translate mechanically.

See:
- [Architecture overview](docs/architecture/ARCHITECTURE.md)
- [Module boundaries](docs/architecture/MODULE_BOUNDARIES.md)
- [Aljabr and AQLI integration](docs/architecture/INTEGRATION_ALJABR_AQLI.md)
- [Upstream migration map](docs/migration/MIGRATION_MAP.md)
- [Initial upstream source and provenance audit](docs/migration/UPSTREAM_AUDIT.md)
- [Architecture decisions](docs/adr/README.md)
- [M0–M7 roadmap](docs/ROADMAP.md)
- [Contributing and agent guidance](AGENTS.md)

## Build

Requires JDK 21 or newer and Maven 3.9 or newer.

~~~bash
mvn -B verify
~~~

The Maven reactor starts deliberately small. Modules will be added as their contracts and ownership are validated.

## License

License selection and upstream attribution review are tracked as M0 work. No license is implied by this initial scaffold.
