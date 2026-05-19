package dev.lhoopy.spleef.stats;

public final class PlayerStatistics {
    private final String name;
    private final long gamesPlayed;
    private final long wins;
    private final long blocksBroken;
    private final long snowballsFound;
    private final long snowballsThrown;
    private final long snowballBlocksBroken;
    private final long kills;
    private final long deaths;

    public PlayerStatistics(String name, long gamesPlayed, long wins, long blocksBroken, long snowballsFound, long snowballsThrown, long snowballBlocksBroken, long kills, long deaths) {
        this.name = name;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.blocksBroken = blocksBroken;
        this.snowballsFound = snowballsFound;
        this.snowballsThrown = snowballsThrown;
        this.snowballBlocksBroken = snowballBlocksBroken;
        this.kills = kills;
        this.deaths = deaths;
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
