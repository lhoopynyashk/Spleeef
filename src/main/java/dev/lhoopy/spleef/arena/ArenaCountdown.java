package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.Main;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

class ArenaCountdown {
    private final Main plugin;
    private final Arena arena;
    private final int countdownSeconds;

    private BukkitTask task;

    ArenaCountdown(Main plugin, Arena arena, int countdownSeconds) {
        this.plugin = plugin;
        this.arena = arena;
        this.countdownSeconds = countdownSeconds;
    }

    void start() {
        if (task != null || arena.getState() != GameState.WAITING) {
            return;
        }

        arena.setState(GameState.STARTING);
        task = new BukkitRunnable() {
            int time = countdownSeconds;

            @Override
            public void run() {
                if (!arena.canStart()) {
                    ArenaCountdown.this.cancel(arena.getMessage("not-enough"));
                    return;
                }

                if (time <= 0) {
                    arena.startGame();
                    return;
                }

                arena.broadcast(arena.getMessage("countdown").replace("{time}", String.valueOf(time)));
                arena.updateScoreboards();
                time--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    void cancel(String message) {
        stop();
        arena.setState(GameState.WAITING);
        arena.broadcast(message);
        arena.updateScoreboards();
    }

    void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}
