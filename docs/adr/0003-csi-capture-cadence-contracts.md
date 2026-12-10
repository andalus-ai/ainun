# ADR 0003: Model CSI capture cadence without assuming periodic sampling

- Status: Accepted
- Date: 2026-12-10
- Scope: `ainun-core` M1 timing contracts

## Context

CSI capture streams can be irregular: frames may be delayed, batched, dropped or absent. A nominal device setting is not evidence of the actual arrival interval. Wall-clock timestamps may be adjusted, while monotonic timestamps are only comparable within a source clock epoch.

## Decision

1. Keep the existing raw `CsiFrame` timestamp fields unchanged.
2. Add `CsiCaptureTiming` as an immutable wrapper that associates a frame with a clock-domain identity, source-local sequence number and optional nominal interval.
3. Treat nominal interval as configured/declared metadata, never as an observed measurement.
4. Derive an observed interval only between two captures from the same source and clock domain, with strictly increasing sequence numbers and non-decreasing monotonic timestamps.
5. Report sequence advance and missing sequence-value count. Never synthesize or interpolate missing captures.
6. Expose observed average frame rate only when elapsed monotonic time is positive. Clearly distinguish frame cadence from RF sampling rate.
7. Require a new clock-domain/epoch identity when a source restarts and resets its sequence or monotonic counter.

## Consequences

- Irregular capture timing and sequence gaps are representable without changing the raw frame API.
- Cross-source or cross-epoch monotonic subtraction is rejected.
- Consumers can distinguish a nominal configured cadence from an observed interval.
- The contract does not prove that a source sequence counter is contiguous; adapters must document that guarantee before interpreting gaps as lost frames.
- This does not implement acquisition, scheduling, buffering, backpressure, cadence estimation over windows, or RF sampling-rate inference.

## Rejected alternatives

### Assume the nominal rate describes every frame

Rejected because real capture paths can jitter, batch, stall or drop frames.

### Infer timing from wall-clock timestamps

Rejected because wall clocks can be adjusted and do not provide a monotonic elapsed-time basis.

### Fill sequence gaps with synthetic frames

Rejected because interpolation invents measurements and can conceal capture loss from downstream signal processing.
