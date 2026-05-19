package dev.lhoopy.spleef.arena;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.List;

class ArenaScoreboard {
    private final String arenaName;
    private final int minPlayers;
    private final int maxPlayers;

    ArenaScoreboard(String arenaName, int minPlayers, int maxPlayers) {
        this.arenaName = arenaName;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
    }

    void update(List<Player> players, GameState state, int playerCount) {
        for (Player player : players) {
            Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
            Objective objective = scoreboard.registerNewObjective("spleef", "dummy");
            objective.setDisplayName(ChatColor.AQUA + "Сплиф");
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);

            objective.getScore(ChatColor.WHITE + "Арена: " + ChatColor.GREEN + arenaName).setScore(4);
            objective.getScore(ChatColor.WHITE + "Статус: " + ChatColor.YELLOW + state.getDisplayName()).setScore(3);
            objective.getScore(ChatColor.WHITE + "Игроки: " + ChatColor.YELLOW + playerCount + "/" + maxPlayers).setScore(2);
            objective.getScore(ChatColor.WHITE + "Мин.: " + ChatColor.YELLOW + minPlayers).setScore(1);

            player.setScoreboard(scoreboard);
        }
    }
}
