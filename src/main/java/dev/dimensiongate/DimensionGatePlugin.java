package dev.dimensiongate;

import dev.dimensiongate.command.DimensionGateCommand;
import dev.dimensiongate.config.GateConfig;
import dev.dimensiongate.listener.DimensionListener;
import dev.dimensiongate.service.GateService;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;

public final class DimensionGatePlugin extends JavaPlugin {

    private GateConfig gateConfig;
    private GateService gateService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.gateConfig = GateConfig.from(getConfig(), getLogger());
        this.gateService = new GateService(gateConfig, Clock.systemUTC());

        getServer().getPluginManager().registerEvents(new DimensionListener(gateService), this);

        PluginCommand command = getCommand("dimensiongate");
        if (command != null) {
            DimensionGateCommand executor = new DimensionGateCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().severe("Failed to register /dimensiongate command; check plugin.yml.");
        }

        getLogger().info("DimensionGate enabled.");
    }

    public void reloadPluginConfig() {
        reloadConfig();
        this.gateConfig = GateConfig.from(getConfig(), getLogger());
        this.gateService.updateConfig(this.gateConfig);
    }

    public void setDimensionLocked(org.bukkit.World.Environment environment, boolean locked) {
        String key = GateConfig.configKeyFor(environment);
        if (key == null) {
            throw new IllegalArgumentException("Unsupported dimension: " + environment);
        }
        getConfig().set("dimensions." + key + ".locked", locked);
        if (!locked) {
            getConfig().set("dimensions." + key + ".unlock-at", "");
        }
        saveConfig();
        reloadPluginConfig();
    }

    public GateService getGateService() {
        return gateService;
    }
}
