package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.Main;
import dev.lhoopy.spleef.player.PlayerStateService;
import dev.lhoopy.spleef.stats.StatisticsService;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class Arena {
    private static final long KILL_CREDIT_TIME_MILLIS = 15000L;

    private final Main plugin;
    private final StatisticsService statsService;
    private final String name;
    private final int minPlayers;
    private final int maxPlayers;
    private final double loseY;
    private final double snowballDropChance;
    private final Set<UUID> players = new HashSet<>();
    private final List<Location> spawnLocations = new ArrayList<>();
    private final FloorHistory floorHistory = new FloorHistory(KILL_CREDIT_TIME_MILLIS);
    private final ArenaFloor floor;
    private final ArenaBlockActions blockActions;
    private final ArenaGameSetup gameSetup;
    private final ArenaShrink shrink;
    private final ArenaMessages messages;
    private final ArenaScoreboard scoreboard;
    private final PlayerStateService playerStateService;
    private final ArenaEliminations eliminations;
    private final ArenaCountdown countdown;
    private final ArenaLoseChecker loseChecker;

    private GameState state = GameState.WAITING;

    Arena(Main plugin, StatisticsService statsService, String name, int minPlayers, int maxPlayers, int countdownSeconds, double loseY, Location lobbyLocation, World floorWorld, int floorY, int floorMinX, int floorMaxX, int floorMinZ, int floorMaxZ, boolean shrinkEnabled, int shrinkStartAfterSeconds, int shrinkIntervalSeconds, double snowballDropChance, int snowballRadius, Map<String, String> messages) {
        this.plugin = plugin;
        this.statsService = statsService;
        this.name = name;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.loseY = loseY;
        this.snowballDropChance = snowballDropChance;
        this.floor = new ArenaFloor(floorWorld, floorY, floorMinX, floorMaxX, floorMinZ, floorMaxZ);
        this.blockActions = new ArenaBlockActions(statsService, floor, floorHistory, snowballRadius);
        this.shrink = new ArenaShrink(plugin, this, floor, shrinkEnabled, shrinkStartAfterSeconds, shrinkIntervalSeconds);
        this.messages = new ArenaMessages(name, minPlayers, maxPlayers, messages);
        this.scoreboard = new ArenaScoreboard(name, minPlayers, maxPlayers);
        this.playerStateService = new PlayerStateService(lobbyLocation);
        this.gameSetup = new ArenaGameSetup(statsService, floor, floorHistory, playerStateService);
        this.eliminations = new ArenaEliminations(statsService, players, floorHistory, shrink, playerStateService, this.messages, this::broadcast);
        this.countdown = new ArenaCountdown(plugin, this, countdownSeconds);
        this.loseChecker = new ArenaLoseChecker(plugin, this);
    }

    public String getName() {
        return name;
    }

    public boolean isRunning() {
        return state == GameState.RUNNING;
    }

    public String getStateDisplayName() {
        return state.getDisplayName();
    }

    public int getPlayerCount() {
        return players.size();
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public double getLoseY() {
        return loseY;
    }

    public double getSnowballDropChance() {
        return snowballDropChance;
    }

    public boolean canStart() {
        return players.size() >= minPlayers;
    }

    public boolean canJoin() {
        return (state == GameState.WAITING || state == GameState.STARTING) && players.size() < maxPlayers;
    }

    public boolean isPlaying(Player player) {
        return players.contains(player.getUniqueId());
    }

    void addSpawnLocation(Location spawnLocation) {
        spawnLocations.add(spawnLocation);
    }

    List<Location> getSpawnLocations() {
        return spawnLocations;
    }

    public void addPlayer(Player player) {
        playerStateService.save(player);
        players.add(player.getUniqueId());
        broadcast(message("join").replace("{player}", player.getName()));
        updateScoreboards();
    }

    public void leavePlayer(Player player) {
        if (!players.remove(player.getUniqueId())) {
            return;
        }

        player.sendMessage(message("you-left"));

        eliminations.restorePlayer(player);
        broadcast(message("left").replace("{player}", player.getName()));
        handlePlayerCountChange();
    }

    public void quitPlayer(Player player) {
        if (!players.remove(player.getUniqueId())) {
            return;
        }

        eliminations.restorePlayer(player);
        broadcast(message("quit").replace("{player}", player.getName()));
        handlePlayerCountChange();
    }

    public List<Player> getPlayers() {
        List<Player> onlinePlayers = new ArrayList<>();

        for (UUID uuid : players) {
            Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                onlinePlayers.add(player);
            }
        }

        return onlinePlayers;
    }

    void broadcast(String message) {
        for (Player player : getPlayers()) {
            player.sendMessage(message);
        }
    }

    public String getMessage(String key) {
        return message(key);
    }

    public void startCountdown() {
        countdown.start();
    }

    void startGame() {
        countdown.stop();

        if (!canStart()) {
            countdown.cancel(message("not-enough"));
            return;
        }

        if (spawnLocations.isEmpty()) {
            countdown.cancel(message("no-spawns"));
            return;
        }

        state = GameState.RUNNING;
        gameSetup.prepare(getPlayers(), spawnLocations);

        loseChecker.start();
        shrink.start();
        broadcast(message("start"));
        updateScoreboards();
    }

    public boolean isInsideFloor(Block block) {
        return blockActions.isInsideFloor(block);
    }

    public void recordPlayerBlockBreak(Player player, Block block) {
        blockActions.recordPlayerBlockBreak(player, block);
    }

    public void recordSnowballFound(Player player) {
        blockActions.recordSnowballFound(player);
    }

    public void recordSnowballThrown(Player player) {
        blockActions.recordSnowballThrown(player);
    }

    public void breakSnowballArea(Player player, Location center) {
        blockActions.breakSnowballArea(player, center);
    }

    public void eliminatePlayer(Player player) {
        if (eliminations.eliminate(player)) {
            checkWinner();
        }
    }

    public void handleDeath(Player player) {
        if (eliminations.handleDeath(player)) {
            checkWinner();
        }
    }

    public void removePlayerAfterNormalDeath(Player player) {
        if (eliminations.removeAfterNormalDeath(player)) {
            handlePlayerCountChange();
        }
    }

    public boolean isWaitingForRespawnRestore(Player player) {
        return eliminations.isWaitingForRespawnRestore(player);
    }

    public void restoreAfterRespawn(Player player) {
        eliminations.restoreAfterRespawn(player);
    }

    private void checkWinner() {
        if (state != GameState.RUNNING) {
            return;
        }

        if (players.size() > 1) {
            updateScoreboards();
            return;
        }

        if (players.size() == 1) {
            List<Player> onlinePlayers = getPlayers();
            Player winner = onlinePlayers.isEmpty() ? null : onlinePlayers.get(0);
            endGame(winner);
            return;
        }

        endGame(null);
    }

    private void endGame(Player winner) {
        if (state == GameState.ENDING) {
            return;
        }

        state = GameState.ENDING;
        countdown.stop();
        loseChecker.stop();
        shrink.stop();

        if (winner != null) {
            statsService.recordWin(winner);
            broadcast(message("winner").replace("{winner}", winner.getName()));
        }

        broadcast(message("end"));

        for (Player player : getPlayers()) {
            eliminations.restorePlayer(player);
        }

        players.clear();
        resetFloor();
    }

    private void handlePlayerCountChange() {
        if (state == GameState.STARTING && !canStart()) {
            countdown.cancel(message("not-enough"));
            return;
        }

        if (state == GameState.RUNNING) {
            checkWinner();
            return;
        }

        updateScoreboards();
    }

    private void resetFloor() {
        floor.regenerate(plugin, new Runnable() {
            @Override
            public void run() {
                state = GameState.WAITING;
            }
        });
    }

    public void cleanup() {
        countdown.stop();
        loseChecker.stop();
        shrink.stop();
        floor.stopRegeneration();

        for (Player player : getPlayers()) {
            eliminations.restorePlayer(player);
        }

        players.clear();
        playerStateService.clear();
        eliminations.clear();
        floorHistory.clear();
        floor.buildInstantly();
        floor.resetBounds();
        state = GameState.WAITING;
    }

    GameState getState() {
        return state;
    }

    void setState(GameState state) {
        this.state = state;
    }

    void updateScoreboards() {
        scoreboard.update(getPlayers(), state, players.size());
    }

    private String message(String key) {
        return messages.get(key, players.size());
    }
}

