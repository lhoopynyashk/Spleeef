package dev.lhoopy.spleef.config;

import dev.lhoopy.spleef.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArenaConfigLoader {
    private static final int DEFAULT_MIN_PLAYERS = 2;
    private static final int DEFAULT_MAX_PLAYERS = 16;
    private static final int DEFAULT_COUNTDOWN_SECONDS = 10;
    private static final int DEFAULT_SHRINK_START_SECONDS = 30;
    private static final int DEFAULT_SHRINK_INTERVAL_SECONDS = 15;
    private static final double DEFAULT_SNOWBALL_DROP_CHANCE = 0.02;
    private static final int DEFAULT_SNOWBALL_RADIUS = 1;

    private final Main plugin;

    public ArenaConfigLoader(Main plugin) {
        this.plugin = plugin;
    }

    public List<ArenaConfig> loadArenas() {
        List<ArenaConfig> arenaConfigs = new ArrayList<>();
        ConfigurationSection arenasSection = plugin.getConfig().getConfigurationSection("arenas");

        if (arenasSection == null) {
            plugin.getLogger().severe("В config.yml не найден раздел arenas.");
            return arenaConfigs;
        }

        for (String arenaName : arenasSection.getKeys(false)) {
            ArenaConfig arenaConfig = loadArena(arenaName);

            if (arenaConfig != null) {
                arenaConfigs.add(arenaConfig);
            }
        }

        return arenaConfigs;
    }

    private ArenaConfig loadArena(String arenaName) {
        String path = "arenas." + arenaName;
        int minPlayers = plugin.getConfig().getInt(path + ".minPlayers", DEFAULT_MIN_PLAYERS);
        int maxPlayers = plugin.getConfig().getInt(path + ".maxPlayers", DEFAULT_MAX_PLAYERS);
        int countdownSeconds = plugin.getConfig().getInt(path + ".countdown", DEFAULT_COUNTDOWN_SECONDS);
        double loseY = plugin.getConfig().getDouble(path + ".loseY");
        Location lobbyLocation = loadLocation(path + ".lobby");
        World floorWorld = loadWorld(path + ".floor");
        int floorY = plugin.getConfig().getInt(path + ".floor.y");
        int floorMinX = plugin.getConfig().getInt(path + ".floor.minX");
        int floorMaxX = plugin.getConfig().getInt(path + ".floor.maxX");
        int floorMinZ = plugin.getConfig().getInt(path + ".floor.minZ");
        int floorMaxZ = plugin.getConfig().getInt(path + ".floor.maxZ");
        boolean shrinkEnabled = plugin.getConfig().getBoolean(path + ".shrink.enabled", true);
        int shrinkStartAfterSeconds = plugin.getConfig().getInt(path + ".shrink.startAfter", DEFAULT_SHRINK_START_SECONDS);
        int shrinkIntervalSeconds = plugin.getConfig().getInt(path + ".shrink.interval", DEFAULT_SHRINK_INTERVAL_SECONDS);
        double snowballDropChance = plugin.getConfig().getDouble(path + ".snowball.dropChance", DEFAULT_SNOWBALL_DROP_CHANCE);
        int snowballRadius = plugin.getConfig().getInt(path + ".snowball.radius", DEFAULT_SNOWBALL_RADIUS);
        Map<String, String> messages = loadMessages(path + ".messages");
        List<Location> spawnLocations = loadSpawns(arenaName, path + ".spawns");

        if (minPlayers < 1) {
            plugin.getLogger().severe("Арена " + arenaName + " не загружена: minPlayers должен быть больше 0.");
            return null;
        }

        if (maxPlayers < minPlayers) {
            plugin.getLogger().severe("Арена " + arenaName + " не загружена: maxPlayers меньше minPlayers.");
            return null;
        }

        if (countdownSeconds < 1) {
            plugin.getLogger().severe("Арена " + arenaName + " не загружена: countdown должен быть больше 0.");
            return null;
        }

        if (lobbyLocation == null) {
            plugin.getLogger().severe("Арена " + arenaName + " не загружена: неверно настроен lobby.");
            return null;
        }

        if (floorWorld == null) {
            plugin.getLogger().severe("Арена " + arenaName + " не загружена: неверно настроен мир пола.");
            return null;
        }

        if (floorMinX > floorMaxX || floorMinZ > floorMaxZ) {
            plugin.getLogger().severe("Арена " + arenaName + " не загружена: границы пола указаны неправильно.");
            return null;
        }

        if (shrinkStartAfterSeconds < 1) {
            shrinkStartAfterSeconds = DEFAULT_SHRINK_START_SECONDS;
        }

        if (shrinkIntervalSeconds < 1) {
            shrinkIntervalSeconds = DEFAULT_SHRINK_INTERVAL_SECONDS;
        }

        if (snowballDropChance < 0.0 || snowballDropChance > 1.0) {
            plugin.getLogger().severe("Арена " + arenaName + " не загружена: snowball.dropChance должен быть от 0 до 1.");
            return null;
        }

        if (snowballRadius < 0) {
            snowballRadius = DEFAULT_SNOWBALL_RADIUS;
        }

        if (spawnLocations.isEmpty()) {
            plugin.getLogger().severe("Арена " + arenaName + " не загружена: не настроены точки появления.");
            return null;
        }

        return new ArenaConfig(
                arenaName,
                minPlayers,
                maxPlayers,
                countdownSeconds,
                loseY,
                lobbyLocation,
                floorWorld,
                floorY,
                floorMinX,
                floorMaxX,
                floorMinZ,
                floorMaxZ,
                shrinkEnabled,
                shrinkStartAfterSeconds,
                shrinkIntervalSeconds,
                snowballDropChance,
                snowballRadius,
                messages,
                spawnLocations
        );
    }

    private List<Location> loadSpawns(String arenaName, String path) {
        List<Location> spawnLocations = new ArrayList<>();
        ConfigurationSection spawnsSection = plugin.getConfig().getConfigurationSection(path);

        if (spawnsSection == null) {
            plugin.getLogger().severe("У арены " + arenaName + " нет раздела spawns.");
            return spawnLocations;
        }

        for (String spawnName : spawnsSection.getKeys(false)) {
            Location spawnLocation = loadLocation(path + "." + spawnName);

            if (spawnLocation != null) {
                spawnLocations.add(spawnLocation);
            }
        }

        return spawnLocations;
    }

    private Map<String, String> loadMessages(String path) {
        Map<String, String> messages = new HashMap<>();
        ConfigurationSection messagesSection = plugin.getConfig().getConfigurationSection(path);

        if (messagesSection == null) {
            return messages;
        }

        for (String key : messagesSection.getKeys(false)) {
            messages.put(key, plugin.getConfig().getString(path + "." + key));
        }

        return messages;
    }

    private Location loadLocation(String path) {
        World world = loadWorld(path);

        if (world == null) {
            return null;
        }

        double x = plugin.getConfig().getDouble(path + ".x");
        double y = plugin.getConfig().getDouble(path + ".y");
        double z = plugin.getConfig().getDouble(path + ".z");
        float yaw = (float) plugin.getConfig().getDouble(path + ".yaw");
        float pitch = (float) plugin.getConfig().getDouble(path + ".pitch");

        return new Location(world, x, y, z, yaw, pitch);
    }

    private World loadWorld(String path) {
        String worldName = plugin.getConfig().getString(path + ".world");

        if (worldName == null || worldName.trim().isEmpty()) {
            plugin.getLogger().severe("Не указан мир в config.yml по пути: " + path);
            return null;
        }

        World world = Bukkit.getWorld(worldName);

        if (world == null) {
            plugin.getLogger().severe("Мир " + worldName + " не найден.");
            return null;
        }

        return world;
    }
}
