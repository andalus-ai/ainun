# Module boundaries

## Initial rule

Start with a small Maven reactor. Do not create a module for every upstream Rust crate before the Java ownership model is understood. The first module, ainun-core, contains only stable, dependency-light domain contracts.

## Candidate module map

| Candidate module | Responsibility | May depend on |
|---|---|---|
| ainun-core | Domain identifiers, time/unit conventions, common result and capability contracts | JDK only |
| ainun-csi | CSI frame representation, normalization and source-independent CSI semantics | core |
| ainun-signal | Sensing-specific CSI algorithms and feature pipelines | core, csi; optional Aljabr adapter |
| ainun-presence | Presence and motion domain estimators | core, csi, signal |
| ainun-vitals | Breathing, heart-rate and other vital estimators | core, csi, signal |
| ainun-pose | Pose inference contracts and sensing-specific interpretation | core; optional AQLI adapter |
| ainun-tracking | Temporal association and track state | core, pose |
| ainun-spatial | Coordinate frames, spatial fusion and environment semantics | core, tracking |
| ainun-pipeline | Streaming composition, backpressure and lifecycle | core and selected domain APIs |
| ainun-hardware | Device and firmware adapters | core, csi |
| ainun-storage | Raw/derived data persistence adapters | core and domain APIs |
| ainun-server | REST/WebSocket and service hosting | pipeline, integrations |
| ainun-integrations | MQTT, Home Assistant, Matter and other external systems | core and relevant ports |
| ainun-cli | Command-line product interface | application APIs |
| ainun-testkit | Reusable fixtures and test support | selected public contracts |

## Dependency direction

~~~mermaid
flowchart BT
  CORE[ainun-core]
  CSI[ainun-csi]
  SIG[ainun-signal]
  DOMAIN[Presence / Vitals / Pose / Tracking / Spatial]
  PIPE[ainun-pipeline]
  EDGE[Hardware / Storage / Integrations]
  APP[Server / CLI]
  CORE --> CSI --> SIG --> DOMAIN
  CORE --> PIPE
  DOMAIN --> PIPE
  CORE --> EDGE
  PIPE --> APP
  EDGE --> APP
~~~

The diagram expresses conceptual dependencies; ports should keep adapters outside the core.

## Optional integration modules

When integrations are introduced, use separate Ainun-owned adapters such as ainun-aljabr and ainun-aqli. These adapters depend on Ainun contracts and the corresponding external public API. Core modules must not import Aljabr or AQLI classes.

Avoid a single integration module that makes both libraries mandatory. Users must be able to select either integration independently.

## Extraction test

Move a capability to Aljabr or AQLI only if all are true:

1. Its semantics are independent of Wi-Fi sensing and Ainun product workflows.
2. It has a stable public contract that does not expose implementation-library types.
3. At least one other plausible consumer exists or it clearly belongs to that library's mission.
4. Extraction does not create a dependency from Aljabr/AQLI back to Ainun.
5. Conformance tests can validate provider equivalence and edge cases.

Otherwise, keep it in Ainun.
