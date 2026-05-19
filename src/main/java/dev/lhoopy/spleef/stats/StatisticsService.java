package dev.lhoopy.spleef.stats;

import org.bukkit.entity.Player;

import java.util.UUID;

public interface StatisticsService {
    void recordGamePlayed(Player player);

    void recordWin(Player player);

    void recordBlocksBroken(Player player, int amount);

    void recordSnowballFound(Player player);

    void recordSnowballThrown(Player player);

    void recordSnowballBlocksBroken(Player player, int amount);

    void recordDeath(Player player);

    void recordKill(UUID uuid, String name);

    void showTop(Player player);

    void close();
}
