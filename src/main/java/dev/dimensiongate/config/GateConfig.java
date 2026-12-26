package dev.dimensiongate.config;

import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Logger;

public final class GateConfig {

    private final String prefix;
    private final String bypassPermission;
    private final boolean blockCrossDimensionTeleports;
    private final long messageCooldownMillis;
    private final Map<World.Environment, GateRule> rules;

    public GateConfig(
            String prefix,
            String bypassPermission,
            boolean blockCrossDimensionTeleports,
            long messageCooldownMillis,
            Map<World.Environment, GateRule> rules
    ) {
        this.prefix = prefix;
        this.bypassPermission = bypassPermission;
        this.blockCrossDimensionTeleports = blockCrossDimensionTeleports;
        this.messageCooldownMillis = messageCooldownMillis;
        EnumMap<World.Environment, GateRule> copy = new EnumMap<>(World.Environment.class);
        copy.putAll(rules);
        this.rules = Collections.unmodifiableMap(copy);
    }

    public static GateConfig from(FileConfiguration config, Logger logger) {
        String prefix = config.getString("prefix", "<dark_gray>[<gold>DimensionGate</gold>]</dark_gray> ");
        String bypassPermission = config.getString("bypass-permission", "dimensiongate.bypass");
        boolean blockTeleports = config.getBoolean("block-cross-dimension-teleports", true);
        long cooldownSeconds = Math.max(0L, config.getLong("message-cooldown-seconds", 3L));

        Map<World.Environment, GateRule> rules = new EnumMap<>(World.Environment.class);
        loadRule(config, logger, World.Environment.NETHER, "nether", rules);
        loadRule(config, logger, World.Environment.THE_END, "the_end", rules);

        return new GateConfig(prefix, bypassPermission, blockTeleports, cooldownSeconds * 1000L, rules);
    }

    private static void loadRule(
            FileConfiguration config,
            Logger logger,
            World.Environment environment,
            String key,
            Map<World.Environment, GateRule> target
    ) {
        ConfigurationSection section = config.getConfigurationSection("dimensions." + key);
        if (section == null) {
            return;
        }

        boolean locked = section.getBoolean("locked", false);
        boolean blockPortalCreation = section.getBoolean("block-portal-creation", false);
        String denyMessage = section.getString("deny-message", "<red>This dimension is currently locked.</red>");
        String rawUnlockAt = section.getString("unlock-at", "").trim();

        Instant unlockAt = null;
        if (!rawUnlockAt.isEmpty()) {
            try {
                unlockAt = Instant.parse(rawUnlockAt);
            } catch (DateTimeParseException ex) {
                logger.warning("Invalid ISO-8601 unlock-at timestamp for '" + key + "': " + rawUnlockAt);
            }
        }

        target.put(environment, new GateRule(locked, unlockAt, blockPortalCreation, denyMessage));
    }

    public static String configKeyFor(World.Environment environment) {
        return switch (environment) {
            case NETHER -> "nether";
            case THE_END -> "the_end";
            default -> null;
        };
    }

    public String getPrefix() {
        return prefix;
    }

    public String getBypassPermission() {
        return bypassPermission;
    }

    public boolean isBlockCrossDimensionTeleports() {
        return blockCrossDimensionTeleports;
    }

    public long getMessageCooldownMillis() {
        return messageCooldownMillis;
    }

    public GateRule getRule(World.Environment environment) {
        return rules.get(environment);
    }
}
