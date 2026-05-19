package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.Main;
import dev.lhoopy.spleef.config.ArenaConfig;
import dev.lhoopy.spleef.config.ArenaConfigLoader;
import dev.lhoopy.spleef.stats.StatisticsService;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class ArenaManager {
    private final Main plugin;
    private final StatisticsService statsService;
    private final ArenaConfigLoader arenaConfigLoader;
    private final Map<String, Arena> arenas = new LinkedHashMap<>();

    public ArenaManager(Main plugin, StatisticsService statsService) {
        this.plugin = plugin;
        this.statsService = statsService;
        this.arenaConfigLoader = new ArenaConfigLoader(plugin);
        loadArenas();
    }

    public Arena getArena(String name) {
        if (name == null) {
            return null;
        }

        return arenas.get(name.toLowerCase());
    }

    public Arena getDefaultArena() {
        Arena defaultArena = getArena("default");

        if (defaultArena != null) {
            return defaultArena;
        }

        for (Arena arena : arenas.values()) {
            return arena;
        }

        return null;
    }

    public Arena getPlayerArena(Player player) {
        for (Arena arena : arenas.values()) {
            if (arena.isPlaying(player)) {
                return arena;
            }
        }

        return null;
    }

    public Arena getRespawnRestoreArena(Player player) {
        for (Arena arena : arenas.values()) {
            if (arena.isWaitingForRespawnRestore(player)) {
                return arena;
            }
        }

        return null;
    }

    public Arena getAvailableArena() {
        for (Arena arena : arenas.values()) {
            if (arena.canJoin()) {
                return arena;
            }
        }

        return null;
    }

    public Collection<Arena> getArenas() {
        return arenas.values();
    }

    public void cleanup() {
        for (Arena arena : arenas.values()) {
            arena.cleanup();
        }
    }

    private void loadArenas() {
        for (ArenaConfig config : arenaConfigLoader.loadArenas()) {
            Arena arena = new Arena(
                    plugin,
                    statsService,
                    config.getName(),
                    config.getMinPlayers(),
                    config.getMaxPlayers(),
                    config.getCountdownSeconds(),
                    config.getLoseY(),
                    config.getLobbyLocation(),
                    config.getFloorWorld(),
                    config.getFloorY(),
                    config.getFloorMinX(),
                    config.getFloorMaxX(),
                    config.getFloorMinZ(),
                    config.getFloorMaxZ(),
                    config.isShrinkEnabled(),
                    config.getShrinkStartAfterSeconds(),
                    config.getShrinkIntervalSeconds(),
                    config.getSnowballDropChance(),
                    config.getSnowballRadius(),
                    config.getMessages()
            );

            for (Location spawnLocation : config.getSpawnLocations()) {
                arena.addSpawnLocation(spawnLocation);
            }

            arenas.put(config.getName().toLowerCase(), arena);
            plugin.getLogger().info("Загружена арена: " + config.getName());
        }

        plugin.getLogger().info("Всего загружено арен: " + arenas.size());
    }
}
