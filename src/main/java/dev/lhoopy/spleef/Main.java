package dev.lhoopy.spleef;

import dev.lhoopy.spleef.arena.ArenaManager;
import dev.lhoopy.spleef.command.SpleefCommand;
import dev.lhoopy.spleef.listener.BlockBreakListener;
import dev.lhoopy.spleef.listener.PlayerCommandListener;
import dev.lhoopy.spleef.listener.PlayerDamageListener;
import dev.lhoopy.spleef.listener.PlayerDeathListener;
import dev.lhoopy.spleef.listener.PlayerQuitListener;
import dev.lhoopy.spleef.listener.PlayerRespawnListener;
import dev.lhoopy.spleef.listener.SnowballHitListener;
import dev.lhoopy.spleef.listener.SnowballThrowListener;
import dev.lhoopy.spleef.stats.StatisticsService;
import dev.lhoopy.spleef.stats.StatisticsServiceFactory;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
    private ArenaManager arenaManager;
    private StatisticsService statsService;

    @Override
    public void onEnable() {
        getLogger().info("Плагин сплифа включен.");
        saveDefaultConfig();

        statsService = StatisticsServiceFactory.create(this);
        arenaManager = new ArenaManager(this, statsService);
        getCommand("spleef").setExecutor(new SpleefCommand(arenaManager, statsService));
        getServer().getPluginManager().registerEvents(new BlockBreakListener(arenaManager), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(arenaManager), this);
        getServer().getPluginManager().registerEvents(new PlayerDamageListener(arenaManager), this);
        getServer().getPluginManager().registerEvents(new SnowballHitListener(arenaManager), this);
        getServer().getPluginManager().registerEvents(new SnowballThrowListener(arenaManager), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(arenaManager), this);
        getServer().getPluginManager().registerEvents(new PlayerRespawnListener(this, arenaManager), this);
        getServer().getPluginManager().registerEvents(new PlayerCommandListener(this, arenaManager), this);
    }

    @Override
    public void onDisable() {
        if (arenaManager != null) {
            arenaManager.cleanup();
        }

        if (statsService != null) {
            statsService.close();
        }
    }
}

