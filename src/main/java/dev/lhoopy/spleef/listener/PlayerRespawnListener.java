package dev.lhoopy.spleef.listener;

import dev.lhoopy.spleef.Main;
import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerRespawnListener implements Listener {
    private final Main plugin;
    private final ArenaManager arenaManager;

    public PlayerRespawnListener(Main plugin, ArenaManager arenaManager) {
        this.plugin = plugin;
        this.arenaManager = arenaManager;
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Arena arena = arenaManager.getRespawnRestoreArena(event.getPlayer());

        if (arena == null) {
            return;
        }

        plugin.getServer().getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                arena.restoreAfterRespawn(event.getPlayer());
            }
        });
    }
}

