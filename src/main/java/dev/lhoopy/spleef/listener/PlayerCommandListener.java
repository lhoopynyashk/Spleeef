package dev.lhoopy.spleef.listener;

import dev.lhoopy.spleef.Main;
import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlayerCommandListener implements Listener {
    private final ArenaManager arenaManager;
    private final Set<String> blockedCommands;

    public PlayerCommandListener(Main plugin, ArenaManager arenaManager) {
        this.arenaManager = arenaManager;

        List<String> configuredCommands = plugin.getConfig().getStringList("settings.blockedCommandsDuringGame");
        this.blockedCommands = new HashSet<>();

        for (String command : configuredCommands) {
            if (command == null || command.trim().isEmpty()) {
                continue;
            }

            String normalizedCommand = command.trim().toLowerCase();

            if (normalizedCommand.startsWith("/")) {
                normalizedCommand = normalizedCommand.substring(1);
            }

            blockedCommands.add(normalizedCommand);
        }
    }

    @EventHandler
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        Arena arena = arenaManager.getPlayerArena(player);

        if (arena == null || !arena.isRunning()) {
            return;
        }

        String command = event.getMessage().substring(1).split(" ")[0].toLowerCase();

        if (command.contains(":")) {
            command = command.substring(command.indexOf(":") + 1);
        }

        if (command.equals("spleef")) {
            return;
        }

        if (blockedCommands.contains(command)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Эту команду нельзя использовать во время игры в сплиф.");
        }
    }
}

