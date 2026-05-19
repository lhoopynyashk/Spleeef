package dev.lhoopy.spleef.arena;

import java.util.UUID;

class FloorAction {
    private final UUID playerId;
    private final String playerName;
    private final long time;

    FloorAction(UUID playerId, String playerName, long time) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.time = time;
    }

    UUID getPlayerId() {
        return playerId;
    }

    String getPlayerName() {
        return playerName;
    }

    long getTime() {
        return time;
    }
}

