# ADR-0001: Standalone product and ownership

- Status: Accepted
- Date: 2026-12-01

## Context

Ainun is the Java refactor and evolution of sensing capabilities researched in RuView. It must be independently useful and must not become a subproject of Aljabr or AQLI.

## Decision

Ainun is a standalone product repository. It owns wireless sensing and spatial intelligence domain behavior. Aljabr may provide neutral computation; AQLI may provide model execution. Both are optional and may be used independently or together.

A capability moves to Aljabr or AQLI only when its semantics are genuinely neutral and fit that library's responsibility. Ainun-specific algorithms, data meaning, and workflows remain in Ainun.

## Consequences

- Ainun has its own versioning, build, documentation, release and compatibility policy.
- Core and domain modules do not depend on Aljabr or AQLI.
- Optional adapters isolate integrations.
- Aljabr and AQLI must not depend on Ainun.
