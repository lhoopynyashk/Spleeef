package dev.lhoopy.spleef.command;

import dev.lhoopy.spleef.stats.StatisticsService;
import org.bukkit.entity.Player;

final class TopSubCommand implements SpleefSubCommand {
    private final StatisticsService statsService;

    TopSubCommand(StatisticsService statsService) {
        this.statsService = statsService;
    }

    @Override
    public String getName() {
        return "top";
    }

    @Override
    public String getUsage() {
        return "top";
    }

    @Override
    public String getDescription() {
        return "топ игроков по статистике";
    }

    @Override
    public void execute(Player player, String[] args) {
        statsService.showTop(player);
    }
}
