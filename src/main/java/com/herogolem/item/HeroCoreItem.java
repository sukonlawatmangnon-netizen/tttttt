package com.herogolem.item;

import com.herogolem.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Dropped when the knight falls before his ascension. Place it to let him sleep again. */
public class HeroCoreItem extends Item {
    public HeroCoreItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        BlockState state = ModRegistry.SLUMBERING_HERO.get().defaultBlockState();
        if (!level.getBlockState(pos).canBeReplaced()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state, 3);
        }
        context.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }

    public static ItemStack stack() {
        return new ItemStack(ModRegistry.HERO_CORE.get());
    }
}
