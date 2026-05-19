package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.player.PlayerStateService;
import dev.lhoopy.spleef.stats.StatisticsService;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

class ArenaEliminations {
    private final StatisticsService statsService;
    private final Set<UUID> players;
    private final Set<UUID> pendingRespawnRestore = new HashSet<>();
    private final FloorHistory floorHistory;
    private final ArenaShrink shrink;
    private final PlayerStateService playerStateService;
    private final ArenaMessages messages;
    private final Consumer<String> broadcaster;

    ArenaEliminations(StatisticsService statsService, Set<UUID> players, FloorHistory floorHistory, ArenaShrink shrink, PlayerStateService playerStateService, ArenaMessages messages, Consumer<String> broadcaster) {
        this.statsService = statsService;
        this.players = players;
        this.floorHistory = floorHistory;
        this.shrink = shrink;
        this.playerStateService = playerStateService;
        this.messages = messages;
        this.broadcaster = broadcaster;
    }

    boolean eliminate(Player player) {
        if (!players.remove(player.getUniqueId())) {
            return false;
        }

        recordStats(player);
        player.sendMessage(message("you-eliminated"));
        restorePlayer(player);
        broadcast(message("eliminated").replace("{player}", player.getName()));
        return true;
    }

    boolean handleDeath(Player player) {
        if (!players.remove(player.getUniqueId())) {
            return false;
        }

        pendingRespawnRestore.add(player.getUniqueId());
        recordStats(player);
        broadcast(message("eliminated").replace("{player}", player.getName()));
        return true;
    }

    boolean removeAfterNormalDeath(Player player) {
        if (!players.remove(player.getUniqueId())) {
            return false;
        }

        playerStateService.forget(player);
        broadcast(message("left").replace("{player}", player.getName()));
        return true;
    }

    boolean isWaitingForRespawnRestore(Player player) {
        return pendingRespawnRestore.contains(player.getUniqueId());
    }

    void restoreAfterRespawn(Player player) {
        if (pendingRespawnRestore.remove(player.getUniqueId())) {
            restorePlayer(player);
        }
    }

    void restorePlayer(Player player) {
        shrink.removePlayer(player);
        playerStateService.restore(player);
    }

    void clear() {
        pendingRespawnRestore.clear();
    }

    private void recordStats(Player player) {
        statsService.recordDeath(player);

        FloorAction floorAction = floorHistory.findRecentActionNear(player);

        if (floorAction != null) {
            statsService.recordKill(floorAction.getPlayerId(), floorAction.getPlayerName());
        }
    }

    private void broadcast(String message) {
        broadcaster.accept(message);
    }

    private String message(String key) {
        return messages.get(key, players.size());
    }
}
