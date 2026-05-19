package dev.lhoopy.spleef.command;

import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

final class ArenaListPrinter {
    private ArenaListPrinter() {
    }

    static void send(Player player, ArenaManager arenaManager) {
        player.sendMessage(ChatColor.AQUA + "Арены сплифа:");

        for (Arena arena : arenaManager.getArenas()) {
            player.sendMessage(ChatColor.GRAY + "- " + ChatColor.WHITE + arena.getName()
                    + ChatColor.GRAY + " | " + ChatColor.YELLOW + arena.getStateDisplayName()
                    + ChatColor.GRAY + " | " + ChatColor.GREEN + arena.getPlayerCount() + "/" + arena.getMaxPlayers());
        }
    }
}
