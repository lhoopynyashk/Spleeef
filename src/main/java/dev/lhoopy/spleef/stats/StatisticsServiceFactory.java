package dev.lhoopy.spleef.stats;

import dev.lhoopy.spleef.Main;
import dev.lhoopy.spleef.database.MongoStatisticsRepository;

public final class StatisticsServiceFactory {
    private StatisticsServiceFactory() {
    }

    public static StatisticsService create(Main plugin) {
        return new DefaultStatisticsService(plugin, new MongoStatisticsRepository(plugin));
    }
}
