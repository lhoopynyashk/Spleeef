package dev.lhoopy.spleef.listener;

import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.projectiles.ProjectileSource;

public class SnowballThrowListener implements Listener {
    private final ArenaManager arenaManager;

    public SnowballThrowListener(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Snowball)) {
            return;
        }

        ProjectileSource shooter = ((Snowball) event.getEntity()).getShooter();

        if (!(shooter instanceof Player)) {
            return;
        }

        Player player = (Player) shooter;
        Arena arena = arenaManager.getPlayerArena(player);

        if (arena == null || !arena.isRunning()) {
            return;
        }

        arena.recordSnowballThrown(player);
    }
}

