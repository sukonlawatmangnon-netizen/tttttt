package com.herogolem.block;

import com.herogolem.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Deepest point of the secret sanctum. Holds exactly one Secret Soul Orb. */
public class SoulPedestalBlock extends Block {
    public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");

    public SoulPedestalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVATED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVATED);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(ACTIVATED)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(ACTIVATED, true), 3);
            ItemStack orb = new ItemStack(ModRegistry.SOUL_ORB.get());
            if (!player.getInventory().add(orb)) {
                player.drop(orb, false);
            }
            player.sendSystemMessage(Component.translatable("message.herogolem.orb"));
        }
        return InteractionResult.SUCCESS;
    }
}
