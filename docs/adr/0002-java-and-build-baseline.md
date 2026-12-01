# ADR-0002: Java and build baseline

- Status: Accepted for initial scaffold
- Date: 2026-12-01

## Context

Ainun needs a predictable Java baseline while architecture and runtime requirements are being audited.

## Decision

Use Java 21 as the initial compilation baseline and Maven as the build system. Keep public APIs compatible with the declared release target. Revisit the Java baseline before the first production release based on deployment targets and ecosystem dependencies.

## Consequences

- Avoid APIs newer than Java 21 in production modules.
- Use Maven reactor modules with explicit dependencies.
- A Java baseline increase requires an ADR update and compatibility review.
