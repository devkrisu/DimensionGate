package dev.dimensiongate.command;

import dev.dimensiongate.DimensionGatePlugin;
import dev.dimensiongate.service.GateService;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public final class DimensionGateCommand implements TabExecutor {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final List<String> SUBCOMMANDS = List.of("status", "lock", "unlock", "reload");
    private static final List<String> DIMENSIONS = List.of("nether", "end");

    private final DimensionGatePlugin plugin;

    public DimensionGateCommand(DimensionGatePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            if (!sender.hasPermission("dimensiongate.status")) {
                send(sender, "<red>You do not have permission to view dimension status.</red>");
                return true;
            }
            sendStatus(sender);
            return true;
        }

        if (!sender.hasPermission("dimensiongate.admin")) {
            send(sender, "<red>You do not have permission to run this command.</red>");
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "reload" -> {
                plugin.reloadPluginConfig();
                send(sender, "<green>Configuration reloaded.</green>");
            }
            case "lock", "unlock" -> {
                if (args.length < 2) {
                    send(sender, "<yellow>Usage: /" + label + " " + sub + " <nether|end></yellow>");
                    return true;
                }
                World.Environment env = parseDimension(args[1]);
                if (env == null) {
                    send(sender, "<red>Unknown dimension '" + args[1] + "'. Use 'nether' or 'end'.</red>");
                    return true;
                }
                boolean lock = sub.equals("lock");
                plugin.setDimensionLocked(env, lock);
                send(sender, (lock ? "<red>Locked " : "<green>Unlocked ") + displayName(env) + ".</" + (lock ? "red" : "green") + ">");
            }
            default -> send(sender, "<yellow>Usage: /" + label + " <status|lock|unlock|reload></yellow>");
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args
    ) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return SUBCOMMANDS.stream()
                    .filter(s -> s.startsWith(prefix))
                    .filter(s -> s.equals("status") ? sender.hasPermission("dimensiongate.status") : sender.hasPermission("dimensiongate.admin"))
                    .toList();
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("lock") || args[0].equalsIgnoreCase("unlock"))
                && sender.hasPermission("dimensiongate.admin")) {
            String prefix = args[1].toLowerCase(Locale.ROOT);
            return DIMENSIONS.stream().filter(d -> d.startsWith(prefix)).toList();
        }
        return List.of();
    }

    private void sendStatus(CommandSender sender) {
        GateService service = plugin.getGateService();
        send(sender, "<gold>Dimension Status:</gold>");
        sendDimensionLine(sender, service, World.Environment.NETHER);
        sendDimensionLine(sender, service, World.Environment.THE_END);
    }

    private void sendDimensionLine(CommandSender sender, GateService service, World.Environment env) {
        boolean locked = service.isLocked(env);
        String state = locked ? "<red>LOCKED</red>" : "<green>OPEN</green>";
        String extra = service.timeUntilUnlock(env)
                .map(d -> " <gray>(unlocks in " + GateService.formatDuration(d) + ")</gray>")
                .orElse("");
        sender.sendMessage(MINI_MESSAGE.deserialize(" <gray>-</gray> <white>" + displayName(env) + ":</white> " + state + extra));
    }

    private void send(CommandSender sender, String message) {
        String prefix = plugin.getGateService().getConfig().getPrefix();
        sender.sendMessage(MINI_MESSAGE.deserialize(prefix + message));
    }

    private static World.Environment parseDimension(String input) {
        return switch (input.toLowerCase(Locale.ROOT)) {
            case "nether" -> World.Environment.NETHER;
            case "end", "the_end" -> World.Environment.THE_END;
            default -> null;
        };
    }

    private static String displayName(World.Environment env) {
        return switch (env) {
            case NETHER -> "The Nether";
            case THE_END -> "The End";
            default -> env.name();
        };
    }
}
