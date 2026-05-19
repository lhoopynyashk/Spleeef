package dev.lhoopy.spleef.listener;

import dev.lhoopy.spleef.arena.Arena;
import dev.lhoopy.spleef.arena.ArenaManager;
import dev.lhoopy.spleef.item.SpleefItems;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class BlockBreakListener implements Listener {
    private final ArenaManager arenaManager;

    public BlockBreakListener(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Arena arena = arenaManager.getPlayerArena(event.getPlayer());

        if (arena == null) {
            return;
        }

        if (!arena.isRunning()) {
            event.setCancelled(true);
            return;
        }

        if (event.getBlock().getType() != Material.SNOW_BLOCK) {
            event.setCancelled(true);
            return;
        }

        if (!arena.isInsideFloor(event.getBlock())) {
            event.setCancelled(true);
            return;
        }

        event.setDropItems(false);
        arena.recordPlayerBlockBreak(event.getPlayer(), event.getBlock());

        if (ThreadLocalRandom.current().nextDouble() >= arena.getSnowballDropChance()) {
            return;
        }

        HashMap<Integer, ItemStack> leftoverItems = event.getPlayer().getInventory().addItem(SpleefItems.createSnowball());
        arena.recordSnowballFound(event.getPlayer());
        event.getPlayer().sendMessage(arena.getMessage("snowball-found"));

        for (Map.Entry<Integer, ItemStack> entry : leftoverItems.entrySet()) {
            event.getBlock().getWorld().dropItemNaturally(
                    event.getBlock().getLocation().add(0.5, 0.5, 0.5),
                    entry.getValue()
            );
        }
    }
}

