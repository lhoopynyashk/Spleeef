package dev.lhoopy.spleef.database;

import dev.lhoopy.spleef.stats.PlayerStatistics;
import dev.lhoopy.spleef.stats.PlayerStatsUpdate;

import java.util.List;

public interface StatisticsRepository {
    boolean isAvailable();

    boolean saveAll(List<PlayerStatsUpdate> updates);

    List<PlayerStatistics> findTop(int limit);

    void close();
}
