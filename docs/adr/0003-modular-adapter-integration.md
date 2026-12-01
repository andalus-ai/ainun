# ADR-0003: Modular adapter integration

- Status: Accepted
- Date: 2026-12-01

## Context

Ainun can benefit from Aljabr, AQLI and hardware/vendor libraries, but must remain independently buildable and avoid coupling its domain model to providers.

## Decision

Integrations are isolated in Ainun-owned adapter modules. Core and sensing-domain modules depend on Ainun contracts, not provider implementations. Optional dependencies are not placed in the root parent dependency set.

## Consequences

- Aljabr and AQLI can be selected independently.
- Provider capability support and fallback behavior must be explicit.
- Provider-specific types do not leak through Ainun public APIs.
