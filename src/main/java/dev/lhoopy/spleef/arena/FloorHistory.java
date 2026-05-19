package dev.lhoopy.spleef.arena;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

class FloorHistory {
    private final long killCreditMillis;
    private final Map<String, FloorAction> actionsByBlock = new HashMap<>();

    FloorHistory(long killCreditMillis) {
        this.killCreditMillis = killCreditMillis;
    }

    void remember(Player player, Block block) {
        actionsByBlock.put(key(block.getX(), block.getZ()), new FloorAction(
                player.getUniqueId(),
                player.getName(),
                System.currentTimeMillis()
        ));
    }

    FloorAction findRecentActionNear(Player player) {
        int playerX = player.getLocation().getBlockX();
        int playerZ = player.getLocation().getBlockZ();
        long now = System.currentTimeMillis();
        FloorAction bestAction = null;

        for (int x = playerX - 1; x <= playerX + 1; x++) {
            for (int z = playerZ - 1; z <= playerZ + 1; z++) {
                FloorAction action = actionsByBlock.get(key(x, z));

                if (action == null || action.getPlayerId().equals(player.getUniqueId())) {
                    continue;
                }

                if (now - action.getTime() > killCreditMillis) {
                    continue;
                }

                if (bestAction == null || action.getTime() > bestAction.getTime()) {
                    bestAction = action;
                }
            }
        }

        return bestAction;
    }

    void clear() {
        actionsByBlock.clear();
    }

    private String key(int x, int z) {
        return x + ":" + z;
    }
}

