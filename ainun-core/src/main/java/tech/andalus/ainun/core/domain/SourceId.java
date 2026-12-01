package tech.andalus.ainun.core.domain;

/** Stable identifier for a physical or logical sensing source. */
public record SourceId(String value) {
    public SourceId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("source id must not be blank");
        }
        value = value.trim();
    }
}
