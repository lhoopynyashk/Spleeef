package dev.lhoopy.spleef.config;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.List;
import java.util.Map;

public final class ArenaConfig {
    private final String name;
    private final int minPlayers;
    private final int maxPlayers;
    private final int countdownSeconds;
    private final double loseY;
    private final Location lobbyLocation;
    private final World floorWorld;
    private final int floorY;
    private final int floorMinX;
    private final int floorMaxX;
    private final int floorMinZ;
    private final int floorMaxZ;
    private final boolean shrinkEnabled;
    private final int shrinkStartAfterSeconds;
    private final int shrinkIntervalSeconds;
    private final double snowballDropChance;
    private final int snowballRadius;
    private final Map<String, String> messages;
    private final List<Location> spawnLocations;

    ArenaConfig(String name, int minPlayers, int maxPlayers, int countdownSeconds, double loseY, Location lobbyLocation, World floorWorld, int floorY, int floorMinX, int floorMaxX, int floorMinZ, int floorMaxZ, boolean shrinkEnabled, int shrinkStartAfterSeconds, int shrinkIntervalSeconds, double snowballDropChance, int snowballRadius, Map<String, String> messages, List<Location> spawnLocations) {
        this.name = name;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.countdownSeconds = countdownSeconds;
        this.loseY = loseY;
        this.lobbyLocation = lobbyLocation;
        this.floorWorld = floorWorld;
        this.floorY = floorY;
        this.floorMinX = floorMinX;
        this.floorMaxX = floorMaxX;
        this.floorMinZ = floorMinZ;
        this.floorMaxZ = floorMaxZ;
        this.shrinkEnabled = shrinkEnabled;
        this.shrinkStartAfterSeconds = shrinkStartAfterSeconds;
        this.shrinkIntervalSeconds = shrinkIntervalSeconds;
        this.snowballDropChance = snowballDropChance;
        this.snowballRadius = snowballRadius;
        this.messages = messages;
        this.spawnLocations = spawnLocations;
    }

    public String getName() {
        return name;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public int getCountdownSeconds() {
        return countdownSeconds;
    }

    public double getLoseY() {
        return loseY;
    }

    public Location getLobbyLocation() {
        return lobbyLocation;
    }

    public World getFloorWorld() {
        return floorWorld;
    }

    public int getFloorY() {
        return floorY;
    }

    public int getFloorMinX() {
        return floorMinX;
    }

    public int getFloorMaxX() {
        return floorMaxX;
    }

    public int getFloorMinZ() {
        return floorMinZ;
    }

    public int getFloorMaxZ() {
        return floorMaxZ;
    }

    public boolean isShrinkEnabled() {
        return shrinkEnabled;
    }

    public int getShrinkStartAfterSeconds() {
        return shrinkStartAfterSeconds;
    }

    public int getShrinkIntervalSeconds() {
        return shrinkIntervalSeconds;
    }

    public double getSnowballDropChance() {
        return snowballDropChance;
    }

    public int getSnowballRadius() {
        return snowballRadius;
    }

    public Map<String, String> getMessages() {
        return messages;
    }

    public List<Location> getSpawnLocations() {
        return spawnLocations;
    }
}
