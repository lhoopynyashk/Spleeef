package dev.lhoopy.spleef.item;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class SpleefItems {
    private static final String SHOVEL_NAME = ChatColor.AQUA + "Лопата для сплифа";

    private SpleefItems() {
    }

    public static ItemStack createShovel() {
        ItemStack shovel = new ItemStack(Material.DIAMOND_SPADE);
        shovel.addEnchantment(Enchantment.DIG_SPEED, 5);

        ItemMeta meta = shovel.getItemMeta();
        meta.setDisplayName(SHOVEL_NAME);
        shovel.setItemMeta(meta);

        return shovel;
    }

    public static ItemStack createSnowball() {
        return new ItemStack(Material.SNOW_BALL);
    }

    public static void removeGameItems(Player player) {
        Inventory inventory = player.getInventory();

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);

            if (item == null) {
                continue;
            }

            if (item.getType() == Material.SNOW_BALL || isSpleefShovel(item)) {
                inventory.setItem(slot, null);
            }
        }
    }

    private static boolean isSpleefShovel(ItemStack item) {
        if (item.getType() != Material.DIAMOND_SPADE) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.hasDisplayName() && SHOVEL_NAME.equals(meta.getDisplayName());
    }
}

