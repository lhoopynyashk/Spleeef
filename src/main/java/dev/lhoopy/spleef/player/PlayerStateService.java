package dev.lhoopy.spleef.player;

import dev.lhoopy.spleef.item.SpleefItems;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerStateService {
    private final Location lobbyLocation;
    private final Map<UUID, PlayerSnapshot> snapshots = new HashMap<>();

    public PlayerStateService(Location lobbyLocation) {
        this.lobbyLocation = lobbyLocation;
    }

    public void save(Player player) {
        snapshots.putIfAbsent(player.getUniqueId(), new PlayerSnapshot(player));
    }

    public void restore(Player player) {
        PlayerSnapshot snapshot = snapshots.remove(player.getUniqueId());

        if (snapshot != null) {
            snapshot.restore(player);
            return;
        }

        SpleefItems.removeGameItems(player);
        clearScoreboard(player);
        teleportToLobby(player);
    }

    public void forget(Player player) {
        snapshots.remove(player.getUniqueId());
        clearScoreboard(player);
    }

    private void clearScoreboard(Player player) {
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public void clear() {
        snapshots.clear();
    }

    public void prepareForGame(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(new ItemStack[4]);
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.setGameMode(GameMode.SURVIVAL);
        player.setFlying(false);
        player.setAllowFlight(false);
        player.setFireTicks(0);
    }

    private void teleportToLobby(Player player) {
        if (lobbyLocation != null) {
            player.teleport(lobbyLocation);
        }
    }
}

