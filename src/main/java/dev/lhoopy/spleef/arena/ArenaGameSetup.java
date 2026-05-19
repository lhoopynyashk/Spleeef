package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.item.SpleefItems;
import dev.lhoopy.spleef.player.PlayerStateService;
import dev.lhoopy.spleef.stats.StatisticsService;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;

class ArenaGameSetup {
    private final StatisticsService statsService;
    private final ArenaFloor floor;
    private final FloorHistory floorHistory;
    private final PlayerStateService playerStateService;

    ArenaGameSetup(StatisticsService statsService, ArenaFloor floor, FloorHistory floorHistory, PlayerStateService playerStateService) {
        this.statsService = statsService;
        this.floor = floor;
        this.floorHistory = floorHistory;
        this.playerStateService = playerStateService;
    }

    void prepare(List<Player> players, List<Location> spawnLocations) {
        floor.resetBounds();
        floorHistory.clear();
        floor.buildInstantly();
        preparePlayers(players, spawnLocations);
    }

    private void preparePlayers(List<Player> players, List<Location> spawnLocations) {
        int index = 0;

        for (Player player : players) {
            Location spawnLocation = spawnLocations.get(index % spawnLocations.size());
            playerStateService.prepareForGame(player);
            statsService.recordGamePlayed(player);
            player.teleport(spawnLocation);
            player.getInventory().addItem(SpleefItems.createShovel());
            index++;
        }
    }
}
