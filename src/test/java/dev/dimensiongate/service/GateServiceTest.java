package dev.dimensiongate.service;

import dev.dimensiongate.config.GateConfig;
import dev.dimensiongate.config.GateRule;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GateServiceTest {

    @Test
    void lockedRuleWithoutScheduleRemainsLocked() {
        Instant now = Instant.parse("2026-06-01T12:00:00Z");
        GateConfig config = new GateConfig(
                "[DG] ",
                "dimensiongate.bypass",
                true,
                3000L,
                Map.of(World.Environment.NETHER, new GateRule(true, null, true, "Locked"))
        );
        GateService service = new GateService(config, Clock.fixed(now, ZoneOffset.UTC));

        assertTrue(service.isLocked(World.Environment.NETHER));
        assertTrue(service.shouldBlockPortalCreation(World.Environment.NETHER));
        assertFalse(service.isLocked(World.Environment.NORMAL));
        assertTrue(service.timeUntilUnlock(World.Environment.NETHER).isEmpty());
    }

    @Test
    void scheduledUnlockOpensAtConfiguredInstant() {
        Instant unlockAt = Instant.parse("2026-06-02T18:00:00Z");
        GateConfig config = new GateConfig(
                "",
                "dimensiongate.bypass",
                true,
                3000L,
                Map.of(World.Environment.THE_END, new GateRule(true, unlockAt, false, "End locked. {remaining}"))
        );

        GateService beforeUnlock = new GateService(
                config,
                Clock.fixed(Instant.parse("2026-06-02T16:30:00Z"), ZoneOffset.UTC)
        );
        assertTrue(beforeUnlock.isLocked(World.Environment.THE_END));
        assertEquals(Duration.ofMinutes(90), beforeUnlock.timeUntilUnlock(World.Environment.THE_END).orElseThrow());
        assertEquals("End locked. Unlocks in 1h 30m.", beforeUnlock.resolveDenyMessage(World.Environment.THE_END));

        GateService atUnlock = new GateService(
                config,
                Clock.fixed(unlockAt, ZoneOffset.UTC)
        );
        assertFalse(atUnlock.isLocked(World.Environment.THE_END));
        assertTrue(atUnlock.timeUntilUnlock(World.Environment.THE_END).isEmpty());
    }

    @Test
    void formatDurationOutputsReadableUnits() {
        assertEquals("2d 3h 15m", GateService.formatDuration(Duration.ofDays(2).plusHours(3).plusMinutes(15)));
        assertEquals("45m 10s", GateService.formatDuration(Duration.ofMinutes(45).plusSeconds(10)));
        assertEquals("12s", GateService.formatDuration(Duration.ofSeconds(12)));
    }
}
