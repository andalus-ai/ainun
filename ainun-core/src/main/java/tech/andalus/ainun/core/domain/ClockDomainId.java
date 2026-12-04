package tech.andalus.ainun.core.domain;

/** Identifies the clock domain that produced monotonic timestamps. */
public record ClockDomainId(String value) {
    public ClockDomainId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("clock domain id must not be blank");
        }
        value = value.trim();
    }
}
