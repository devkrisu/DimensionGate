package dev.dimensiongate.service;

import dev.dimensiongate.config.GateConfig;
import dev.dimensiongate.config.GateRule;
import org.bukkit.World;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class GateService {

    private volatile GateConfig config;
    private final Clock clock;

    public GateService(GateConfig config, Clock clock) {
        this.config = Objects.requireNonNull(config, "config");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void updateConfig(GateConfig newConfig) {
        this.config = Objects.requireNonNull(newConfig, "newConfig");
    }

    public GateConfig getConfig() {
        return config;
    }

    public boolean isLocked(World.Environment environment) {
        GateRule rule = config.getRule(environment);
        if (rule == null || !rule.locked()) {
            return false;
        }
        Instant unlockAt = rule.unlockAt();
        if (unlockAt != null && !clock.instant().isBefore(unlockAt)) {
            return false;
        }
        return true;
    }

    public boolean shouldBlockPortalCreation(World.Environment targetEnvironment) {
        GateRule rule = config.getRule(targetEnvironment);
        return rule != null && rule.blockPortalCreation() && isLocked(targetEnvironment);
    }

    public Optional<Duration> timeUntilUnlock(World.Environment environment) {
        GateRule rule = config.getRule(environment);
        if (rule == null || !rule.locked() || rule.unlockAt() == null) {
            return Optional.empty();
        }
        Duration remaining = Duration.between(clock.instant(), rule.unlockAt());
        if (remaining.isZero() || remaining.isNegative()) {
            return Optional.empty();
        }
        return Optional.of(remaining);
    }

    public String resolveDenyMessage(World.Environment environment) {
        GateRule rule = config.getRule(environment);
        String template = rule != null ? rule.denyMessage() : "<red>This dimension is currently locked.</red>";
        String remainingText = timeUntilUnlock(environment)
                .map(duration -> "Unlocks in " + formatDuration(duration) + ".")
                .orElse("");
        return (config.getPrefix() + template.replace("{remaining}", remainingText)).trim();
    }

    public static String formatDuration(Duration duration) {
        long totalSeconds = Math.max(0L, duration.getSeconds());
        long days = totalSeconds / 86_400;
        long hours = (totalSeconds % 86_400) / 3_600;
        long minutes = (totalSeconds % 3_600) / 60;
        long seconds = totalSeconds % 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0 || days > 0) sb.append(hours).append("h ");
        if (minutes > 0 || hours > 0 || days > 0) sb.append(minutes).append("m ");
        if (days == 0 && hours == 0) sb.append(seconds).append("s");
        return sb.toString().trim();
    }
}
