package tech.andalus.ainun.core.domain;

import java.util.Objects;

/** Device-independent identity and declared capabilities of a CSI source. */
public record CsiSourceDescriptor(
        SourceId sourceId,
        ClockMetadata clock,
        CsiSourceCapabilities capabilities) {

    public CsiSourceDescriptor {
        Objects.requireNonNull(sourceId, "sourceId");
        Objects.requireNonNull(clock, "clock");
        Objects.requireNonNull(capabilities, "capabilities");
    }
}
