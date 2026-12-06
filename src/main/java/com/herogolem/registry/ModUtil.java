package com.herogolem.registry;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class ModUtil {
    public static int countItem(Player player, ItemLike item) {
        int total = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(item.asItem())) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static boolean consumeItem(Player player, ItemLike item, int amount) {
        if (countItem(player, item) < amount) {
            return false;
        }
        Inventory inv = player.getInventory();
        int left = amount;
        Item target = item.asItem();
        for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(target)) {
                int take = Math.min(left, stack.getCount());
                stack.shrink(take);
                if (stack.isEmpty()) {
                    inv.setItem(i, ItemStack.EMPTY);
                }
                left -= take;
            }
        }
        return true;
    }

    private ModUtil() {
    }
}
