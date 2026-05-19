package dev.lhoopy.spleef.player;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.Scoreboard;

class PlayerSnapshot {
    private final ItemStack[] contents;
    private final ItemStack[] armorContents;
    private final Location location;
    private final double health;
    private final int foodLevel;
    private final GameMode gameMode;
    private final boolean allowFlight;
    private final boolean flying;
    private final Scoreboard scoreboard;

    public PlayerSnapshot(Player player) {
        this.contents = cloneItems(player.getInventory().getContents());
        this.armorContents = cloneItems(player.getInventory().getArmorContents());
        this.location = player.getLocation().clone();
        this.health = player.getHealth();
        this.foodLevel = player.getFoodLevel();
        this.gameMode = player.getGameMode();
        this.allowFlight = player.getAllowFlight();
        this.flying = player.isFlying();
        this.scoreboard = player.getScoreboard();
    }

    public void restore(Player player) {
        player.getInventory().setContents(cloneItems(contents));
        player.getInventory().setArmorContents(cloneItems(armorContents));
        player.teleport(location);
        player.setHealth(Math.min(health, player.getMaxHealth()));
        player.setFoodLevel(foodLevel);
        player.setGameMode(gameMode);
        player.setAllowFlight(allowFlight);
        player.setFlying(flying && allowFlight);
        player.setScoreboard(scoreboard);
    }

    private ItemStack[] cloneItems(ItemStack[] items) {
        ItemStack[] clonedItems = new ItemStack[items.length];

        for (int i = 0; i < items.length; i++) {
            if (items[i] != null) {
                clonedItems[i] = items[i].clone();
            }
        }

        return clonedItems;
    }
}

