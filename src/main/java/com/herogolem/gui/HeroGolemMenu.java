package com.herogolem.gui;

import com.herogolem.entity.HeroGolemEntity;
import com.herogolem.registry.ModRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/** Armor slots + server-side button actions, so no custom packet channel is needed. */
public class HeroGolemMenu extends AbstractContainerMenu {
    @Nullable
    private final HeroGolemEntity golem;

    public HeroGolemMenu(int id, Inventory inv, int entityId) {
        super(ModRegistry.HERO_GOLEM_MENU.get(), id);
        Entity entity = inv.player.level().getEntity(entityId);
        this.golem = entity instanceof HeroGolemEntity hero ? hero : null;

        if (golem != null) {
            for (int i = 0; i < 4; i++) {
                this.addSlot(new Slot(golem.getArmorInventory(), i, 12 + i * 22, 30) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return stack.getItem() instanceof ArmorItem;
                    }

                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }
                });
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, 9 + row * 9 + col, 20 + col * 18, 148 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 20 + col * 18, 208));
        }
    }

    @Nullable
    public HeroGolemEntity getGolem() {
        return golem;
    }

    @Override
    public boolean stillValid(Player player) {
        return golem != null && golem.isAlive() && golem.isOwnedBy(player) && golem.distanceTo(player) < 12.0D;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack original = slot.getItem().copy();
        ItemStack held = slot.getItem();
        if (index < 4) {
            if (!this.moveItemStackTo(held, 4, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (held.getItem() instanceof ArmorItem) {
            if (!this.moveItemStackTo(held, 0, 4, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (held.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (golem == null || !golem.isOwnedBy(player) || golem.level().isClientSide) {
            return false;
        }
        switch (button) {
            case 0 -> {
                golem.setOrder(HeroGolemEntity.Order.FOLLOW);
                player.sendSystemMessage(Component.translatable("message.herogolem.order_follow"));
            }
            case 1 -> {
                golem.setOrder(HeroGolemEntity.Order.STAY);
                player.sendSystemMessage(Component.translatable("message.herogolem.order_stay"));
            }
            case 2 -> {
                golem.setHome(golem.blockPosition());
                golem.setOrder(HeroGolemEntity.Order.GUARD_HOME);
                player.sendSystemMessage(Component.translatable("message.herogolem.order_guard"));
            }
            case 3 -> golem.repairWithIron(player);
            case 4 -> {
                if (!golem.tryUpgrade(player)) {
                    player.sendSystemMessage(Component.translatable("message.herogolem.upgrade_fail"));
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
