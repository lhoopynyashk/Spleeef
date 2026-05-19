package dev.lhoopy.spleef.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoBulkWriteException;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.WriteModel;
import dev.lhoopy.spleef.Main;
import dev.lhoopy.spleef.stats.PlayerStatistics;
import dev.lhoopy.spleef.stats.PlayerStatsUpdate;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MongoStatisticsRepository implements StatisticsRepository {
    private static final String FIELD_UUID = "uuid";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_GAMES_PLAYED = "gamesPlayed";
    private static final String FIELD_WINS = "wins";
    private static final String FIELD_BLOCKS_BROKEN = "blocksBroken";
    private static final String FIELD_SNOWBALLS_FOUND = "snowballsFound";
    private static final String FIELD_SNOWBALLS_THROWN = "snowballsThrown";
    private static final String FIELD_SNOWBALL_BLOCKS_BROKEN = "snowballBlocksBroken";
    private static final String FIELD_KILLS = "kills";
    private static final String FIELD_DEATHS = "deaths";

    private final Main plugin;

    private MongoClient mongoClient;
    private MongoCollection<Document> collection;
    private volatile boolean available;

    public MongoStatisticsRepository(Main plugin) {
        this.plugin = plugin;
        connect();
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public boolean saveAll(List<PlayerStatsUpdate> updates) {
        if (!available || updates.isEmpty()) {
            return false;
        }

        List<WriteModel<Document>> writes = new ArrayList<>();
        Date now = new Date();

        for (PlayerStatsUpdate update : updates) {
            List<Bson> updateActions = new ArrayList<>();

            updateActions.add(Updates.set(FIELD_NAME, update.getName()));
            updateActions.add(Updates.set("updatedAt", now));
            updateActions.add(Updates.setOnInsert(FIELD_UUID, update.getUuid().toString()));
            updateActions.add(Updates.setOnInsert("createdAt", now));

            addIncrement(updateActions, FIELD_GAMES_PLAYED, update.getGamesPlayed());
            addIncrement(updateActions, FIELD_WINS, update.getWins());
            addIncrement(updateActions, FIELD_BLOCKS_BROKEN, update.getBlocksBroken());
            addIncrement(updateActions, FIELD_SNOWBALLS_FOUND, update.getSnowballsFound());
            addIncrement(updateActions, FIELD_SNOWBALLS_THROWN, update.getSnowballsThrown());
            addIncrement(updateActions, FIELD_SNOWBALL_BLOCKS_BROKEN, update.getSnowballBlocksBroken());
            addIncrement(updateActions, FIELD_KILLS, update.getKills());
            addIncrement(updateActions, FIELD_DEATHS, update.getDeaths());

            writes.add(new UpdateOneModel<>(
                    Filters.eq(FIELD_UUID, update.getUuid().toString()),
                    Updates.combine(updateActions),
                    new UpdateOptions().upsert(true)
            ));
        }

        try {
            collection.bulkWrite(writes, new BulkWriteOptions().ordered(false));
            return true;
        } catch (MongoBulkWriteException exception) {
            plugin.getLogger().severe("Не удалось пачкой обновить статистику сплифа: " + exception.getMessage());
        } catch (MongoException exception) {
            plugin.getLogger().severe("Не удалось сохранить статистику сплифа: " + exception.getMessage());
        }

        return false;
    }

    @Override
    public List<PlayerStatistics> findTop(int limit) {
        List<PlayerStatistics> statistics = new ArrayList<>();

        if (!available) {
            return statistics;
        }

        FindIterable<Document> documents = collection.find()
                .projection(Projections.include(
                        FIELD_NAME,
                        FIELD_GAMES_PLAYED,
                        FIELD_WINS,
                        FIELD_BLOCKS_BROKEN,
                        FIELD_SNOWBALLS_FOUND,
                        FIELD_SNOWBALLS_THROWN,
                        FIELD_SNOWBALL_BLOCKS_BROKEN,
                        FIELD_KILLS,
                        FIELD_DEATHS
                ))
                .sort(Sorts.orderBy(
                        Sorts.descending(FIELD_WINS),
                        Sorts.descending(FIELD_KILLS),
                        Sorts.descending(FIELD_BLOCKS_BROKEN)
                ))
                .limit(limit);

        for (Document document : documents) {
            statistics.add(new PlayerStatistics(
                    document.getString(FIELD_NAME),
                    getLong(document, FIELD_GAMES_PLAYED),
                    getLong(document, FIELD_WINS),
                    getLong(document, FIELD_BLOCKS_BROKEN),
                    getLong(document, FIELD_SNOWBALLS_FOUND),
                    getLong(document, FIELD_SNOWBALLS_THROWN),
                    getLong(document, FIELD_SNOWBALL_BLOCKS_BROKEN),
                    getLong(document, FIELD_KILLS),
                    getLong(document, FIELD_DEATHS)
            ));
        }

        return statistics;
    }

    @Override
    public void close() {
        available = false;

        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
        }
    }

    private void connect() {
        String uri = plugin.getConfig().getString("database.mongodb.uri", "mongodb://localhost:27017");
        String databaseName = plugin.getConfig().getString("database.mongodb.database", "spleef");
        String collectionName = plugin.getConfig().getString("database.mongodb.collection", "player_stats");

        try {
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString(uri))
                    .applyToClusterSettings(builder -> builder.serverSelectionTimeout(3, TimeUnit.SECONDS))
                    .applyToSocketSettings(builder -> builder.connectTimeout(3, TimeUnit.SECONDS).readTimeout(3, TimeUnit.SECONDS))
                    .build();

            mongoClient = MongoClients.create(settings);
            MongoDatabase database = mongoClient.getDatabase(databaseName);
            collection = database.getCollection(collectionName);
            database.runCommand(new Document("ping", 1));
            createIndexes();
            available = true;
            plugin.getLogger().info("Подключение к базе статистики MongoDB выполнено.");
        } catch (MongoException exception) {
            available = false;
            close();
            plugin.getLogger().severe("Не удалось подключиться к MongoDB. Статистика отключена: " + exception.getMessage());
        }
    }

    private void createIndexes() {
        collection.createIndex(Indexes.ascending(FIELD_UUID), new IndexOptions().unique(true));
        collection.createIndex(Indexes.compoundIndex(
                Indexes.descending(FIELD_WINS),
                Indexes.descending(FIELD_KILLS),
                Indexes.descending(FIELD_BLOCKS_BROKEN)
        ));
        collection.createIndex(Indexes.descending(FIELD_SNOWBALLS_THROWN));
    }

    private void addIncrement(List<Bson> updateActions, String field, long amount) {
        if (amount > 0) {
            updateActions.add(Updates.inc(field, amount));
        }
    }

    private long getLong(Document document, String key) {
        Object value = document.get(key);

        if (value instanceof Number) {
            return ((Number) value).longValue();
        }

        return 0;
    }
}
