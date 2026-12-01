# Ainun architecture

## Purpose

Ainun is a standalone Java-first product for wireless sensing and spatial intelligence. It transforms device observations—initially Wi-Fi Channel State Information (CSI)—into sensing events and higher-level estimates such as presence, motion, vital signs, pose, tracking, and spatial context.

The initial migration target is the Rust RuView project. Ainun is a new Java product and architecture, not a mechanical translation or a claim of feature parity.

## Context and ownership

~~~mermaid
flowchart TB
  HW[Wi-Fi CSI devices / radar / UWB]
  subgraph A[Ainun — standalone sensing product]
    ING[Acquisition adapters]
    CORE[Domain contracts]
    SIG[CSI and sensing algorithms]
    PIPE[Streaming pipelines]
    VITAL[Vitals / presence / motion]
    POSE[Pose / tracking / spatial]
    API[Product APIs and integrations]
    ING --> CORE --> SIG --> PIPE
    PIPE --> VITAL
    PIPE --> POSE
    VITAL --> API
    POSE --> API
  end
  AJ[Aljabr — optional reusable computation]
  AQ[AQLI — optional AI runtime]
  HW --> ING
  SIG -. optional DSP and math adapter .-> AJ
  POSE -. optional model execution adapter .-> AQ
~~~

Ainun owns sensing meaning and product behavior. Aljabr and AQLI are optional collaborators, not parent projects or mandatory runtime dependencies.

## Runtime modes

1. Standalone: Ainun uses its portable Java implementations and configured device adapters.
2. Aljabr-assisted: Ainun delegates suitable domain-neutral computation to Aljabr.
3. AQLI-assisted: Ainun delegates model execution and lifecycle to AQLI.
4. Combined: Ainun uses both through independent adapters.

The sensing domain must not change semantics depending on provider selection. Provider-specific numerical tolerances and capability differences must be explicit and tested.

## Proposed bounded contexts

- Acquisition: device discovery, CSI ingestion, timestamps, source metadata, hardware lifecycle.
- Signal interpretation: CSI normalization, phase/amplitude handling, filtering, feature extraction, sensing algorithms.
- Sensing: presence, motion, breathing, heart-rate and other estimators.
- Spatial intelligence: pose, tracking, coordinate frames, fusion, uncertainty and environment models.
- Pipeline orchestration: streaming composition, scheduling, backpressure, cancellation and state.
- Product platform: storage, API, authentication/authorization, CLI, observability and external integrations.

These are conceptual boundaries. They become separate Maven modules only when independent APIs and dependency direction are clear.

## Data and execution principles

- Preserve source timestamps and distinguish capture time from processing time.
- Make units, coordinate systems, sampling rates, channel/subcarrier identity, and calibration state explicit.
- Avoid unbounded queues; every streaming boundary defines capacity and overflow/backpressure policy.
- Represent missing, stale, low-confidence, and invalid observations explicitly.
- Separate raw CSI retention from derived feature/event retention; configure privacy and retention policies.
- Treat pose, vital-sign, and occupancy outputs as estimates with confidence and provenance, not ground truth.

## Non-goals

Ainun is not a general-purpose ML framework, tensor library, or DSP framework. It does not own global Andalus AI routing. It does not require cloud, GPU, or native libraries for its baseline. It does not initially replace device firmware where retaining it is safer.

## Migration status

M0 establishes architecture and migration evidence. No upstream capability is considered migrated until Java implementation, tests, provenance, and validation evidence are present.
