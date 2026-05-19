package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.stats.StatisticsService;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

class ArenaBlockActions {
    private final StatisticsService statsService;
    private final ArenaFloor floor;
    private final FloorHistory floorHistory;
    private final int snowballRadius;

    ArenaBlockActions(StatisticsService statsService, ArenaFloor floor, FloorHistory floorHistory, int snowballRadius) {
        this.statsService = statsService;
        this.floor = floor;
        this.floorHistory = floorHistory;
        this.snowballRadius = snowballRadius;
    }

    boolean isInsideFloor(Block block) {
        return floor.isInside(block);
    }

    void recordPlayerBlockBreak(Player player, Block block) {
        floorHistory.remember(player, block);
        statsService.recordBlocksBroken(player, 1);
    }

    void recordSnowballFound(Player player) {
        statsService.recordSnowballFound(player);
    }

    void recordSnowballThrown(Player player) {
        statsService.recordSnowballThrown(player);
    }

    void breakSnowballArea(Player player, Location center) {
        int brokenBlocks = floor.breakSnowballArea(player, center, snowballRadius, floorHistory);
        statsService.recordSnowballBlocksBroken(player, brokenBlocks);
    }
}
