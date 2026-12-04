package tech.andalus.ainun.core.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CsiSourceDescriptorTest {
    @Test
    void snapshotsCapabilitySetsAndDescribesSourceClock() {
        Set<Long> bandwidths = new java.util.HashSet<>(Set.of(20_000_000L, 40_000_000L));
        CsiSourceCapabilities capabilities =
                new CsiSourceCapabilities(3, 256, bandwidths, true, true);
        bandwidths.clear();

        ClockMetadata clock = new ClockMetadata(
                new ClockDomainId("sensor-clock-1"),
                ClockSynchronizationState.SYNCHRONIZED,
                Optional.of(Duration.ofMillis(2)),
                Optional.of(Instant.parse("2026-12-04T00:00:00Z")));
        CsiSourceDescriptor source =
                new CsiSourceDescriptor(new SourceId("sensor-1"), clock, capabilities);

        assertEquals(Set.of(20_000_000L, 40_000_000L),
                source.capabilities().declaredSupportedBandwidthsHz());
        assertEquals("sensor-clock-1", source.clock().domainId().value());
    }

    @Test
    void rejectsSynchronizedClockWithoutUncertainty() {
        assertThrows(IllegalArgumentException.class, () -> new ClockMetadata(
                new ClockDomainId("clock-1"),
                ClockSynchronizationState.SYNCHRONIZED,
                Optional.empty(),
                Optional.empty()));
    }

    @Test
    void rejectsHoldoverWithoutLastSynchronizationInstant() {
        assertThrows(IllegalArgumentException.class, () -> new ClockMetadata(
                new ClockDomainId("clock-1"),
                ClockSynchronizationState.HOLDOVER,
                Optional.of(Duration.ofMillis(5)),
                Optional.empty()));
    }

    @Test
    void rejectsInvalidCapabilities() {
        assertThrows(IllegalArgumentException.class,
                () -> new CsiSourceCapabilities(0, 128, Set.of(), true, true));
        assertThrows(IllegalArgumentException.class,
                () -> new CsiSourceCapabilities(2, 128, Set.of(-1L), true, true));
    }

    @Test
    void rejectsNullOptionalContainers() {
        assertThrows(NullPointerException.class, () -> new ClockMetadata(
                new ClockDomainId("clock-1"),
                ClockSynchronizationState.UNKNOWN,
                null,
                Optional.empty()));
    }
}
