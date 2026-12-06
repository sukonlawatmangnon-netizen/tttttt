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
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SoulOrbItem extends Item {
    public SoulOrbItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof HeroGolemEntity golem)) {
            return InteractionResult.PASS;
        }
        if (!golem.isOwnedBy(player) || golem.isAscended()) {
            return InteractionResult.PASS;
        }
        if (!target.level().isClientSide) {
            golem.ascend();
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        tooltip.add(Component.literal("\u0E25\u0E39\u0E01\u0E41\u0E01\u0E49\u0E27\u0E27\u0E34\u0E0D\u0E0D\u0E32\u0E13\u0E4C\u0E08\u0E32\u0E01\u0E16\u0E49\u0E33\u0E43\u0E19\u0E17\u0E35\u0E48\u0E2B\u0E31\u0E14\u0E2A\u0E38\u0E14\u0E02\u0E2D\u0E07\u0E2A\u0E16\u0E32\u0E19\u0E4C\u0E25\u0E31\u0E1A"));
        tooltip.add(Component.literal("\u0E43\u0E2B\u0E49\u0E27\u0E35\u0E23\u0E1A\u0E38\u0E23\u0E38\u0E29\u0E40\u0E1E\u0E37\u0E48\u0E2D\u0E40\u0E1B\u0E25\u0E35\u0E48\u0E22\u0E19\u0E23\u0E48\u0E32\u0E07\u0E2A\u0E38\u0E14\u0E22\u0E2D\u0E14 \u00BB \u0E40\u0E2E\u0E37\u0E2D\u0E01\u0E2A\u0E38\u0E14\u0E17\u0E49\u0E32\u0E22"));
    }
}
