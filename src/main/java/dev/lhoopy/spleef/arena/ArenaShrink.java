package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.Main;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

class ArenaShrink {
    private final Main plugin;
    private final Arena arena;
    private final ArenaFloor floor;
    private final boolean enabled;
    private final int startAfterSeconds;
    private final int intervalSeconds;

    private BukkitTask shrinkTask;
    private BukkitTask bossBarTask;
    private BossBar bossBar;
    private int countdownSeconds;
    private int countdownTotalSeconds;

    ArenaShrink(Main plugin, Arena arena, ArenaFloor floor, boolean enabled, int startAfterSeconds, int intervalSeconds) {
        this.plugin = plugin;
        this.arena = arena;
        this.floor = floor;
        this.enabled = enabled;
        this.startAfterSeconds = startAfterSeconds;
        this.intervalSeconds = intervalSeconds;
    }

    void start() {
        if (!enabled || shrinkTask != null) {
            return;
        }

        shrinkTask = new BukkitRunnable() {
            @Override
            public void run() {
                shrinkFloorOneLayer();
            }
        }.runTaskTimer(plugin, startAfterSeconds * 20L, intervalSeconds * 20L);

        startBossBarTask();
    }

    void stop() {
        if (shrinkTask != null) {
            shrinkTask.cancel();
            shrinkTask = null;
        }

        stopBossBarTask();
    }

    void removePlayer(Player player) {
        if (bossBar != null) {
            bossBar.removePlayer(player);
        }
    }

    private void shrinkFloorOneLayer() {
        if (!floor.hasActiveLayer()) {
            stop();
            return;
        }

        arena.broadcast(arena.getMessage("shrink"));
        boolean hasFloorLeft = floor.shrinkOneLayer();
        resetBossBarCountdown(intervalSeconds);

        if (!hasFloorLeft) {
            stop();
        }
    }

    private void startBossBarTask() {
        if (bossBarTask != null) {
            return;
        }

        bossBar = Bukkit.createBossBar("", BarColor.RED, BarStyle.SEGMENTED_10);
        resetBossBarCountdown(startAfterSeconds);

        bossBarTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!arena.isRunning()) {
                    stopBossBarTask();
                    return;
                }

                updateBossBar();

                if (countdownSeconds > 0) {
                    countdownSeconds--;
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void stopBossBarTask() {
        if (bossBarTask != null) {
            bossBarTask.cancel();
            bossBarTask = null;
        }

        if (bossBar != null) {
            bossBar.removeAll();
            bossBar = null;
        }
    }

    private void resetBossBarCountdown(int seconds) {
        countdownSeconds = seconds;
        countdownTotalSeconds = Math.max(1, seconds);
        updateBossBar();
    }

    private void updateBossBar() {
        if (bossBar == null) {
            return;
        }

        double progress = (double) countdownSeconds / countdownTotalSeconds;
        progress = Math.max(0.0, Math.min(1.0, progress));

        bossBar.setProgress(progress);
        bossBar.setTitle(arena.getMessage("shrink-bossbar").replace("{time}", String.valueOf(countdownSeconds)));

        for (Player player : arena.getPlayers()) {
            if (!bossBar.getPlayers().contains(player)) {
                bossBar.addPlayer(player);
            }
        }
    }
}

