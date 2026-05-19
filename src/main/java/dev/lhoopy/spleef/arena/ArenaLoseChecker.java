package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.Main;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

class ArenaLoseChecker {
    private final Main plugin;
    private final Arena arena;

    private BukkitTask task;

    ArenaLoseChecker(Main plugin, Arena arena) {
        this.plugin = plugin;
        this.arena = arena;
    }

    void start() {
        if (task != null) {
            return;
        }

        task = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : arena.getPlayers()) {
                    if (player.getLocation().getY() < arena.getLoseY()) {
                        arena.eliminatePlayer(player);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}
