package dev.lhoopy.spleef.command;

import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.entity.Player;

final class ArenasSubCommand implements SpleefSubCommand {
    private final ArenaManager arenaManager;

    ArenasSubCommand(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @Override
    public String getName() {
        return "arenas";
    }

    @Override
    public String getUsage() {
        return "arenas";
    }

    @Override
    public String getDescription() {
        return "список арен";
    }

    @Override
    public void execute(Player player, String[] args) {
        ArenaListPrinter.send(player, arenaManager);
    }
}
