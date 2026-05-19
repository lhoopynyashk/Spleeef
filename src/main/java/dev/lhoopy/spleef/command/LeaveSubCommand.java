package dev.lhoopy.spleef.command;

import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

final class LeaveSubCommand implements SpleefSubCommand {
    private final ArenaManager arenaManager;

    LeaveSubCommand(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @Override
    public String getName() {
        return "leave";
    }

    @Override
    public String getUsage() {
        return "leave";
    }

    @Override
    public String getDescription() {
        return "выйти из текущей игры";
    }

    @Override
    public void execute(Player player, String[] args) {
        Arena arena = arenaManager.getPlayerArena(player);

        if (arena == null) {
            player.sendMessage(ChatColor.RED + "Ты сейчас не в игре.");
            return;
        }

        arena.leavePlayer(player);
    }
}
