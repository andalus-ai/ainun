package tech.andalus.ainun.core.domain;

/** Stable identifier for one captured or derived frame. */
public record FrameId(String value) {
    public FrameId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("frame id must not be blank");
        }
        value = value.trim();
    }
}
