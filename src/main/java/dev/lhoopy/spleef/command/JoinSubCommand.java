package dev.lhoopy.spleef.command;

import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

final class JoinSubCommand implements SpleefSubCommand {
    private final ArenaManager arenaManager;

    JoinSubCommand(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @Override
    public String getName() {
        return "join";
    }

    @Override
    public String getUsage() {
        return "join [arena]";
    }

    @Override
    public String getDescription() {
        return "зайти на арену";
    }

    @Override
    public void execute(Player player, String[] args) {
        Arena currentArena = arenaManager.getPlayerArena(player);

        if (currentArena != null) {
            player.sendMessage(ChatColor.RED + "Ты уже играешь на арене " + currentArena.getName() + ".");
            return;
        }

        Arena arena = findArena(args);

        if (arena == null) {
            sendArenaNotFound(player, args);
            ArenaListPrinter.send(player, arenaManager);
            return;
        }

        if (!arena.canJoin()) {
            player.sendMessage(ChatColor.RED + "Сейчас нельзя зайти на эту арену.");
            player.sendMessage(ChatColor.GRAY + "Состояние: " + arena.getStateDisplayName() + ", игроки: " + arena.getPlayerCount() + "/" + arena.getMaxPlayers());
            return;
        }

        arena.addPlayer(player);

        if (arena.canStart()) {
            arena.startCountdown();
        }
    }

    private Arena findArena(String[] args) {
        if (args.length > 0) {
            return arenaManager.getArena(args[0]);
        }

        return arenaManager.getAvailableArena();
    }

    private void sendArenaNotFound(Player player, String[] args) {
        if (args.length > 0) {
            player.sendMessage(ChatColor.RED + "Арена " + args[0] + " не найдена.");
            return;
        }

        player.sendMessage(ChatColor.RED + "Сейчас нет свободной арены для сплифа.");
    }
}
