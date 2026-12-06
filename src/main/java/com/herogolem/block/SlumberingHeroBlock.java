package com.herogolem.block;

import com.herogolem.entity.HeroGolemEntity;
import com.herogolem.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Found in a grotto underneath a village. Costs exactly 100 iron ingots to wake the knight. */
public class SlumberingHeroBlock extends Block {
    public static final int AWAKEN_COST = 100;

    public SlumberingHeroBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.IRON_INGOT) || held.getCount() < AWAKEN_COST) {
            if (!level.isClientSide) {
                player.sendSystemMessage(Component.translatable("message.herogolem.need_iron"));
            }
            return InteractionResult.SUCCESS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        held.shrink(AWAKEN_COST);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

        HeroGolemEntity golem = ModRegistry.HERO_GOLEM.get().create(level);
        if (golem != null) {
            golem.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
            golem.setPersistenceRequired();
            golem.tame(player);
            golem.setOwnerUUID(player.getUUID());
            golem.setOrderedToSit(false);
            golem.setCustomName(Component.translatable("entity.herogolem.hero_golem"));
            golem.setCustomNameVisible(true);
            golem.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ModRegistry.createWarriorSword());
            golem.setHome(pos);
            golem.setOrder(HeroGolemEntity.Order.FOLLOW);
            golem.recalculateStats();
            level.addFreshEntity(golem);
            golem.sendToOwner(Component.translatable("message.herogolem.awakened"));
        }
        return InteractionResult.SUCCESS;
    }
}
