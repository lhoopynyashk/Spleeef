package dev.lhoopy.spleef.stats;

import java.util.UUID;

public final class PlayerStatsUpdate {
    private final UUID uuid;
    private String name;
    private long gamesPlayed;
    private long wins;
    private long blocksBroken;
    private long snowballsFound;
    private long snowballsThrown;
    private long snowballBlocksBroken;
    private long kills;
    private long deaths;

    PlayerStatsUpdate(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    void updateName(String name) {
        this.name = name;
    }

    void addGamesPlayed(long amount) {
        gamesPlayed += amount;
    }

    void addWins(long amount) {
        wins += amount;
    }

    void addBlocksBroken(long amount) {
        blocksBroken += amount;
    }

    void addSnowballsFound(long amount) {
        snowballsFound += amount;
    }

    void addSnowballsThrown(long amount) {
        snowballsThrown += amount;
    }

    void addSnowballBlocksBroken(long amount) {
        snowballBlocksBroken += amount;
    }

    void addKills(long amount) {
        kills += amount;
    }

    void addDeaths(long amount) {
        deaths += amount;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public long getGamesPlayed() {
        return gamesPlayed;
    }

    public long getWins() {
        return wins;
    }

    public long getBlocksBroken() {
        return blocksBroken;
    }

    public long getSnowballsFound() {
        return snowballsFound;
    }

    public long getSnowballsThrown() {
        return snowballsThrown;
    }

    public long getSnowballBlocksBroken() {
        return snowballBlocksBroken;
    }

    public long getKills() {
        return kills;
    }

    public long getDeaths() {
        return deaths;
    }
}
