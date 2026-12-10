# Ainun engineering guide

## Product identity and ownership
Ainun is a standalone sensing product. Do not move Ainun's domain workflows into Aljabr or AQLI.

- Ainun owns CSI and sensing-domain semantics, calibration, presence, motion, vital signs, pose, tracking, spatial interpretation, pipelines, and product interfaces.
- Aljabr owns domain-neutral mathematics, DSP primitives, numerical methods, statistics, tensor operations, and computational provider contracts.
- AQLI owns model loading, inference execution, model lifecycle, scheduling, and serving.
- Hardware protocols, databases, transports, and external products are integration adapters.

Ainun must remain usable without Aljabr or AQLI. Integrations are optional and replaceable.

## Architecture rules
1. Depend inward on stable domain contracts; keep frameworks and vendors at the edges.
2. Do not create a second general-purpose tensor, DSP, statistics, or model-serving framework in Ainun.
3. Extract code only when its semantics are domain-neutral, independently testable, and useful beyond Ainun.
4. Aljabr and AQLI must never depend on Ainun.
5. Keep public APIs small and explicit about units, timestamps, sampling rates, coordinate frames, and uncertainty.
6. Streaming paths must define ownership, buffering, backpressure, cancellation, and resource limits.
7. Avoid mandatory native/GPU/cloud dependencies. Provide a portable baseline.
8. Avoid reflection-heavy frameworks without a demonstrated need.
9. Verify license and provenance before copying or porting upstream code.
10. Normalize vendor-specific CSI layouts in device adapters; never silently reinterpret raw I/Q buffers.
11. Keep wall-clock instants distinct from source-local monotonic timestamps. Never compare unrelated monotonic clocks.
12. A monotonic timestamp is meaningful only with its declared clock-domain identity.
13. Treat clock uncertainty as adapter-reported metadata; never invent synchronization precision.
14. Treat confidence as a score, not a calibrated probability, unless calibration evidence is documented.
15. Capability declarations are descriptive; do not infer support for undeclared dimension combinations or rates.
16. Preserve raw device-native CSI separately from normalized representations; never relabel values without a documented transformation.
17. Declare amplitude and phase semantics explicitly. Unknown/device-native semantics must remain visible to consumers.
18. Calibration references are source-specific, versioned provenance; their status and validity bounds are assertions from the calibration authority.
19. Record transformation identity, version, application time and, when available, a stable parameter digest. Do not store mutable parameter objects in domain contracts.
20. Metadata contracts do not imply that a normalization or calibration algorithm has been implemented or validated.
21. Treat configured/nominal capture cadence separately from observed cadence; never assume a fixed rate from timestamps alone.
22. Compare monotonic timestamps only when source identity and clock-domain identity match.
23. Sequence gaps are evidence of missing sequence values, not permission to synthesize or interpolate frames.
24. A sequence counter reset requires a new clock-domain/epoch identity; document whether sequence numbers are contiguous for every captured frame.
25. Frame cadence is not the RF sample rate, subcarrier spacing, or CSI sampling frequency.

## Java and build
- Baseline: Java 21; discuss any increase through an ADR.
- Maven is the initial build system.
- Prefer records and sealed interfaces for stable contracts where they improve clarity.
- Do not leak implementation-library types through public APIs.
- Keep module dependencies explicit and acyclic.

## Testing
- Unit-test domain contracts and edge cases.
- CSI fixtures must state stream count, subcarrier count, I/Q ordering, RF metadata, and timestamp semantics.
- Test defensive copying, bounds, overflow and non-finite numeric values.
- Test clock-state invariants, uncertainty requirements, clock-domain identity and immutable capability snapshots.
- Test calibration interval boundaries, source association, transformation ordering and immutable provenance snapshots.
- Test capture sequence gaps, reordered/duplicate sequence numbers, clock-domain mismatch, monotonic timestamp regressions, zero elapsed time and absent nominal cadence.
- Signal algorithms require deterministic fixtures/reference vectors, documented units and numerical tolerances.
- Add differential tests against trusted reference implementations before claiming equivalence.
- Performance tests must state hardware, input size, warm-up, throughput, latency percentiles, and allocation behavior.
- Synthetic data is not evidence of real-world sensing accuracy; use recorded CSI and hardware-in-the-loop validation.

## Documentation and workflow
Update architecture docs and ADRs with architectural changes. Record ownership, dependency direction, failure behavior, and migration status. Distinguish implemented behavior from proposed design. Make focused, reviewable changes. Run `mvn -B verify` for Java changes. Never claim a build passed unless it was actually run with the required JDK and Maven.
