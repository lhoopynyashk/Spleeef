package dev.lhoopy.spleef.stats;

import dev.lhoopy.spleef.Main;
import dev.lhoopy.spleef.database.StatisticsRepository;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

class DefaultStatisticsService implements StatisticsService {
    private static final int DEFAULT_FLUSH_INTERVAL_SECONDS = 5;

    private final Main plugin;
    private final StatisticsRepository repository;
    private final ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
    private final Map<UUID, PlayerStatsUpdate> pendingStats = new HashMap<>();
    private final Object bufferLock = new Object();
    private final int topLimit;
    private final int flushIntervalSeconds;

    DefaultStatisticsService(Main plugin, StatisticsRepository repository) {
        this.plugin = plugin;
        this.repository = repository;
        this.topLimit = plugin.getConfig().getInt("settings.statisticsTopLimit", 10);
        this.flushIntervalSeconds = plugin.getConfig().getInt("settings.statisticsFlushIntervalSeconds", DEFAULT_FLUSH_INTERVAL_SECONDS);
        startFlushTask();
    }

    @Override
    public void recordGamePlayed(Player player) {
        increment(player.getUniqueId(), player.getName(), StatType.GAMES_PLAYED, 1);
    }

    @Override
    public void recordWin(Player player) {
        increment(player.getUniqueId(), player.getName(), StatType.WINS, 1);
    }

    @Override
    public void recordBlocksBroken(Player player, int amount) {
        increment(player.getUniqueId(), player.getName(), StatType.BLOCKS_BROKEN, amount);
    }

    @Override
    public void recordSnowballFound(Player player) {
        increment(player.getUniqueId(), player.getName(), StatType.SNOWBALLS_FOUND, 1);
    }

    @Override
    public void recordSnowballThrown(Player player) {
        increment(player.getUniqueId(), player.getName(), StatType.SNOWBALLS_THROWN, 1);
    }

    @Override
    public void recordSnowballBlocksBroken(Player player, int amount) {
        increment(player.getUniqueId(), player.getName(), StatType.SNOWBALL_BLOCKS_BROKEN, amount);
    }

    @Override
    public void recordDeath(Player player) {
        increment(player.getUniqueId(), player.getName(), StatType.DEATHS, 1);
    }

    @Override
    public void recordKill(UUID uuid, String name) {
        increment(uuid, name, StatType.KILLS, 1);
    }

    @Override
    public void showTop(Player player) {
        if (!repository.isAvailable()) {
            player.sendMessage(ChatColor.RED + "База статистики не подключена.");
            return;
        }

        player.sendMessage(ChatColor.GRAY + "Загружаю топ сплифа...");

        executorService.execute(new Runnable() {
            @Override
            public void run() {
                flushPendingStats();

                List<PlayerStatistics> statistics;

                try {
                    statistics = repository.findTop(topLimit);
                } catch (RuntimeException exception) {
                    sendSync(player, ChatColor.RED + "Не удалось загрузить статистику из MongoDB.");
                    plugin.getLogger().severe("Не удалось загрузить топ сплифа: " + exception.getMessage());
                    return;
                }

                sendTopResult(player, statistics);
            }
        });
    }

    @Override
    public void close() {
        flushPendingStats();
        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException exception) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }

        repository.close();
    }

    private void startFlushTask() {
        if (!repository.isAvailable()) {
            return;
        }

        int safeInterval = Math.max(1, flushIntervalSeconds);

        executorService.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                flushPendingStats();
            }
        }, safeInterval, safeInterval, TimeUnit.SECONDS);
    }

    private void increment(UUID uuid, String name, StatType statType, long amount) {
        if (!repository.isAvailable() || amount <= 0) {
            return;
        }

        synchronized (bufferLock) {
            PlayerStatsUpdate update = pendingStats.computeIfAbsent(uuid, key -> new PlayerStatsUpdate(uuid, name));
            update.updateName(name);
            applyIncrement(update, statType, amount);
        }
    }

    private void applyIncrement(PlayerStatsUpdate update, StatType statType, long amount) {
        switch (statType) {
            case GAMES_PLAYED:
                update.addGamesPlayed(amount);
                return;
            case WINS:
                update.addWins(amount);
                return;
            case BLOCKS_BROKEN:
                update.addBlocksBroken(amount);
                return;
            case SNOWBALLS_FOUND:
                update.addSnowballsFound(amount);
                return;
            case SNOWBALLS_THROWN:
                update.addSnowballsThrown(amount);
                return;
            case SNOWBALL_BLOCKS_BROKEN:
                update.addSnowballBlocksBroken(amount);
                return;
            case KILLS:
                update.addKills(amount);
                return;
            case DEATHS:
                update.addDeaths(amount);
        }
    }

    private void flushPendingStats() {
        if (!repository.isAvailable()) {
            return;
        }

        List<PlayerStatsUpdate> batch = drainPendingStats();

        if (!batch.isEmpty() && !repository.saveAll(batch)) {
            returnToBuffer(batch);
        }
    }

    private List<PlayerStatsUpdate> drainPendingStats() {
        synchronized (bufferLock) {
            List<PlayerStatsUpdate> drainedStats = new ArrayList<>(pendingStats.values());
            pendingStats.clear();
            return drainedStats;
        }
    }

    private void returnToBuffer(List<PlayerStatsUpdate> batch) {
        synchronized (bufferLock) {
            for (PlayerStatsUpdate update : batch) {
                PlayerStatsUpdate bufferedUpdate = pendingStats.computeIfAbsent(
                        update.getUuid(),
                        key -> new PlayerStatsUpdate(update.getUuid(), update.getName())
                );

                bufferedUpdate.updateName(update.getName());
                bufferedUpdate.addGamesPlayed(update.getGamesPlayed());
                bufferedUpdate.addWins(update.getWins());
                bufferedUpdate.addBlocksBroken(update.getBlocksBroken());
                bufferedUpdate.addSnowballsFound(update.getSnowballsFound());
                bufferedUpdate.addSnowballsThrown(update.getSnowballsThrown());
                bufferedUpdate.addSnowballBlocksBroken(update.getSnowballBlocksBroken());
                bufferedUpdate.addKills(update.getKills());
                bufferedUpdate.addDeaths(update.getDeaths());
            }
        }
    }

    private void sendTopResult(Player player, List<PlayerStatistics> statistics) {
        plugin.getServer().getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                player.sendMessage(ChatColor.GOLD + "===== Топ сплифа =====");

                if (statistics.isEmpty()) {
                    player.sendMessage(ChatColor.GRAY + "Статистики пока нет.");
                    return;
                }

                int position = 1;

                for (PlayerStatistics playerStatistics : statistics) {
                    player.sendMessage(ChatColor.YELLOW + "#" + position + " " + ChatColor.WHITE + playerStatistics.getName()
                            + ChatColor.GRAY + " | победы: " + ChatColor.GREEN + playerStatistics.getWins()
                            + ChatColor.GRAY + " | игры: " + ChatColor.AQUA + playerStatistics.getGamesPlayed()
                            + ChatColor.GRAY + " | убийства: " + ChatColor.RED + playerStatistics.getKills()
                            + ChatColor.GRAY + " | смерти: " + ChatColor.DARK_RED + playerStatistics.getDeaths());

                    player.sendMessage(ChatColor.GRAY + "   блоки: " + ChatColor.WHITE + playerStatistics.getBlocksBroken()
                            + ChatColor.GRAY + " | снежки найдено/брошено: " + ChatColor.WHITE + playerStatistics.getSnowballsFound() + "/" + playerStatistics.getSnowballsThrown()
                            + ChatColor.GRAY + " | блоки снежками: " + ChatColor.WHITE + playerStatistics.getSnowballBlocksBroken());
                    position++;
                }
            }
        });
    }

    private void sendSync(Player player, String message) {
        plugin.getServer().getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                player.sendMessage(message);
            }
        });
    }

    private enum StatType {
        GAMES_PLAYED,
        WINS,
        BLOCKS_BROKEN,
        SNOWBALLS_FOUND,
        SNOWBALLS_THROWN,
        SNOWBALL_BLOCKS_BROKEN,
        KILLS,
        DEATHS
    }
}
