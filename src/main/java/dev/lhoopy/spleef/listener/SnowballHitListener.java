package dev.lhoopy.spleef.listener;

import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.projectiles.ProjectileSource;

public class SnowballHitListener implements Listener {
    private final ArenaManager arenaManager;

    public SnowballHitListener(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball)) {
            return;
        }

        Snowball snowball = (Snowball) event.getEntity();
        ProjectileSource shooter = snowball.getShooter();

        if (!(shooter instanceof Player)) {
            return;
        }

        Player player = (Player) shooter;
        Arena arena = arenaManager.getPlayerArena(player);

        if (arena == null || !arena.isRunning()) {
            return;
        }

        arena.breakSnowballArea(player, snowball.getLocation());
    }
}

