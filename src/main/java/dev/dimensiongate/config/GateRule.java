package dev.dimensiongate.config;

import java.time.Instant;

public record GateRule(
        boolean locked,
        Instant unlockAt,
        boolean blockPortalCreation,
        String denyMessage
) {
}
