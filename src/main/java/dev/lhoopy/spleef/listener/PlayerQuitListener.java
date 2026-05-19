package dev.lhoopy.spleef.listener;

import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {
    private final ArenaManager arenaManager;

    public PlayerQuitListener(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Arena arena = arenaManager.getPlayerArena(player);

        if (arena == null) {
            Arena respawnArena = arenaManager.getRespawnRestoreArena(player);

            if (respawnArena != null) {
                respawnArena.restoreAfterRespawn(player);
            }

            return;
        }

        arena.quitPlayer(player);
    }
}

