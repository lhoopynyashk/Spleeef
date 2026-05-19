package dev.lhoopy.spleef.arena;

import dev.lhoopy.spleef.Main;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

class ArenaFloor {
    private static final int BLOCKS_REGENERATED_PER_TICK = 100;

    private final World world;
    private final int y;
    private final int minX;
    private final int maxX;
    private final int minZ;
    private final int maxZ;

    private BukkitTask regenerationTask;
    private int currentMinX;
    private int currentMaxX;
    private int currentMinZ;
    private int currentMaxZ;

    ArenaFloor(World world, int y, int firstX, int secondX, int firstZ, int secondZ) {
        this.world = world;
        this.y = y;
        this.minX = Math.min(firstX, secondX);
        this.maxX = Math.max(firstX, secondX);
        this.minZ = Math.min(firstZ, secondZ);
        this.maxZ = Math.max(firstZ, secondZ);
        resetBounds();
    }

    boolean isInside(Block block) {
        if (world == null) {
            return false;
        }

        return block.getWorld().equals(world)
                && block.getY() == y
                && block.getX() >= currentMinX
                && block.getX() <= currentMaxX
                && block.getZ() >= currentMinZ
                && block.getZ() <= currentMaxZ;
    }

    int breakSnowballArea(Player player, Location center, int radius, FloorHistory floorHistory) {
        if (!isSameWorld(center)) {
            return 0;
        }

        int safeRadius = Math.max(0, radius);
        int centerX = center.getBlockX();
        int centerZ = center.getBlockZ();
        int brokenBlocks = 0;

        for (int x = centerX - safeRadius; x <= centerX + safeRadius; x++) {
            for (int z = centerZ - safeRadius; z <= centerZ + safeRadius; z++) {
                Block block = world.getBlockAt(x, y, z);

                if (isInside(block) && block.getType() == Material.SNOW_BLOCK) {
                    floorHistory.remember(player, block);
                    block.setType(Material.AIR, false);
                    brokenBlocks++;
                }
            }
        }

        return brokenBlocks;
    }

    void resetBounds() {
        currentMinX = minX;
        currentMaxX = maxX;
        currentMinZ = minZ;
        currentMaxZ = maxZ;
    }

    void buildInstantly() {
        if (world == null) {
            return;
        }

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                world.getBlockAt(x, y, z).setType(Material.SNOW_BLOCK, false);
            }
        }
    }

    void regenerate(Main plugin, Runnable whenFinished) {
        stopRegeneration();

        if (world == null) {
            finishRegeneration(whenFinished);
            return;
        }

        regenerationTask = new BukkitRunnable() {
            int x = minX;
            int z = minZ;
            int regeneratedBlocks = 0;
            final int totalBlocks = (maxX - minX + 1) * (maxZ - minZ + 1);

            @Override
            public void run() {
                int blocksThisTick = 0;

                while (blocksThisTick < BLOCKS_REGENERATED_PER_TICK && regeneratedBlocks < totalBlocks) {
                    world.getBlockAt(x, y, z).setType(Material.SNOW_BLOCK, false);

                    regeneratedBlocks++;
                    blocksThisTick++;
                    z++;

                    if (z > maxZ) {
                        z = minZ;
                        x++;
                    }
                }

                if (regeneratedBlocks >= totalBlocks) {
                    regenerationTask = null;
                    cancel();
                    finishRegeneration(whenFinished);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    void stopRegeneration() {
        if (regenerationTask != null) {
            regenerationTask.cancel();
            regenerationTask = null;
        }
    }

    boolean shrinkOneLayer() {
        if (world == null || !hasActiveLayer()) {
            return false;
        }

        for (int x = currentMinX; x <= currentMaxX; x++) {
            world.getBlockAt(x, y, currentMinZ).setType(Material.AIR, false);
            world.getBlockAt(x, y, currentMaxZ).setType(Material.AIR, false);
        }

        for (int z = currentMinZ + 1; z <= currentMaxZ - 1; z++) {
            world.getBlockAt(currentMinX, y, z).setType(Material.AIR, false);
            world.getBlockAt(currentMaxX, y, z).setType(Material.AIR, false);
        }

        currentMinX++;
        currentMaxX--;
        currentMinZ++;
        currentMaxZ--;

        return hasActiveLayer();
    }

    boolean hasActiveLayer() {
        return currentMinX <= currentMaxX && currentMinZ <= currentMaxZ;
    }

    private boolean isSameWorld(Location location) {
        return world != null && location != null && location.getWorld() != null && location.getWorld().equals(world);
    }

    private void finishRegeneration(Runnable whenFinished) {
        resetBounds();

        if (whenFinished != null) {
            whenFinished.run();
        }
    }
}

