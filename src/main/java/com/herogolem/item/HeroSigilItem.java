package com.herogolem.item;

import com.herogolem.entity.HeroGolemEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Right click the knight (or just right click with an empty hand) to open the command screen. */
public class HeroSigilItem extends Item {
    public HeroSigilItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof HeroGolemEntity golem) || !golem.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }
        golem.openMenu(player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("\u0E04\u0E25\u0E34\u0E01\u0E17\u0E35\u0E48\u0E27\u0E35\u0E23\u0E1A\u0E38\u0E23\u0E38\u0E29 \u00BB \u0E40\u0E1B\u0E34\u0E14\u0E40\u0E21\u0E19\u0E39\u0E04\u0E33\u0E2A\u0E31\u0E48\u0E07 / \u0E43\u0E2A\u0E48\u0E40\u0E01\u0E23\u0E32\u0E30 / \u0E0B\u0E48\u0E2D\u0E21 / \u0E2D\u0E31\u0E1E\u0E40\u0E01\u0E23\u0E14"));
    }
}
