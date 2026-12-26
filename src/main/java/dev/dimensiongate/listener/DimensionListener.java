package dev.dimensiongate.listener;

import dev.dimensiongate.service.GateService;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.world.PortalCreateEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DimensionListener implements Listener {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final GateService gateService;
    private final Map<UUID, Long> lastMessageAt = new ConcurrentHashMap<>();

    public DimensionListener(GateService gateService) {
        this.gateService = gateService;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        Location destination = event.getTo();
        if (destination == null || destination.getWorld() == null) {
            return;
        }

        World.Environment fromEnv = event.getFrom().getWorld().getEnvironment();
        World.Environment targetEnv = destination.getWorld().getEnvironment();
        if (fromEnv == targetEnv) {
            return;
        }

        if (shouldDeny(event.getPlayer(), targetEnv)) {
            event.setCancelled(true);
            sendThrottledDenyMessage(event.getPlayer(), targetEnv);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if (!gateService.getConfig().isBlockCrossDimensionTeleports()) {
            return;
        }

        Location destination = event.getTo();
        if (destination == null || destination.getWorld() == null) {
            return;
        }

        World.Environment fromEnv = event.getFrom().getWorld().getEnvironment();
        World.Environment targetEnv = destination.getWorld().getEnvironment();
        if (fromEnv == targetEnv) {
            return;
        }

        if (shouldDeny(event.getPlayer(), targetEnv)) {
            event.setCancelled(true);
            sendThrottledDenyMessage(event.getPlayer(), targetEnv);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPortalCreate(PortalCreateEvent event) {
        if (event.getReason() != PortalCreateEvent.CreateReason.FIRE) {
            return;
        }
        if (!gateService.shouldBlockPortalCreation(World.Environment.NETHER)) {
            return;
        }

        if (event.getEntity() instanceof Player player) {
            if (hasBypass(player)) {
                return;
            }
            event.setCancelled(true);
            sendThrottledDenyMessage(player, World.Environment.NETHER);
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        lastMessageAt.remove(event.getPlayer().getUniqueId());
    }

    private boolean shouldDeny(Player player, World.Environment targetEnvironment) {
        return !hasBypass(player) && gateService.isLocked(targetEnvironment);
    }

    private boolean hasBypass(Player player) {
        String permission = gateService.getConfig().getBypassPermission();
        return permission != null && !permission.isBlank() && player.hasPermission(permission);
    }

    private void sendThrottledDenyMessage(Player player, World.Environment targetEnvironment) {
        long now = System.currentTimeMillis();
        long cooldown = gateService.getConfig().getMessageCooldownMillis();
        Long previous = lastMessageAt.get(player.getUniqueId());

        if (previous != null && (now - previous) < cooldown) {
            return;
        }

        lastMessageAt.put(player.getUniqueId(), now);
        player.sendMessage(MINI_MESSAGE.deserialize(gateService.resolveDenyMessage(targetEnvironment)));
    }
}
