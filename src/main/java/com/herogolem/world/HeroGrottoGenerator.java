package com.herogolem.world;

import com.herogolem.block.SoulPedestalBlock;
import com.herogolem.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/** A grotto is only carved once a player actually walks into the village above it. */
public final class HeroGrottoGenerator {
    private static final TagKey<Structure> VILLAGE = TagKey.create(Registries.STRUCTURE, new ResourceLocation("minecraft", "village"));
    private static final String DATA_NAME = "herogolem_grottos";

    public static void tryGenerate(ServerLevel level, ServerPlayer player) {
        StructureStart start = level.structureManager().getStructureWithPieceAt(player.blockPosition(), VILLAGE);
        if (start == null || !start.isValid()) {
            return;
        }
        BoundingBox box = start.getBoundingBox();
        int cx = (box.minX() + box.maxX()) / 2;
        int cz = (box.minZ() + box.maxZ()) / 2;
        String key = level.dimension().location() + ":" + cx + ":" + cz;
        HeroGrottoData data = level.getDataStorage().computeIfAbsent(HeroGrottoData::load, HeroGrottoData::new, DATA_NAME);
        if (!data.hasGrotto(key)) {
            int y = Math.max(level.getMinBuildHeight() + 24, 36);
            build(level, cx, cz, y);
            data.addGrotto(key);
            data.setSanctum(key, cx + 56, y - 6, cz);
        }
        if (data.isNearSanctum(player.getX(), player.getY(), player.getZ())
                && data.announce(key + ":sanctum:" + player.getUUID())) {
            player.sendSystemMessage(Component.translatable("message.herogolem.sanctum"));
        }
    }

    private static void build(ServerLevel level, int cx, int cz, int y) {
        // --- The sleeping chamber directly under the village -------------------
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                for (int h = 0; h <= 5; h++) {
                    level.setBlock(new BlockPos(cx + x, y + h, cz + z), Blocks.AIR.defaultBlockState(), 3);
                }
                level.setBlock(new BlockPos(cx + x, y - 1, cz + z), Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 3);
                if (Math.abs(x) == 6 || Math.abs(z) == 6) {
                    for (int h = 0; h <= 5; h++) {
                        level.setBlock(new BlockPos(cx + x, y + h, cz + z), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    }
                }
            }
        }
        level.setBlock(new BlockPos(cx, y + 3, cz), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx, y + 1, cz), ModRegistry.SLUMBERING_HERO.get().defaultBlockState(), 3);
        for (int[] corner : new int[][]{{-4, -4}, {-4, 4}, {4, -4}, {4, 4}}) {
            level.setBlock(new BlockPos(cx + corner[0], y, cz + corner[1]), Blocks.LANTERN.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(cx + 6, y + 1, cz + 2), ModRegistry.SEALED_RUNE.get().defaultBlockState(), 3);

        // --- Hidden corridor to the secret sanctum -----------------------------
        for (int x = 6; x <= 49; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int h = 0; h <= 3; h++) {
                    int dy = y - Math.min(6, (x - 6) / 8);
                    level.setBlock(new BlockPos(cx + x, dy + h, cz + z), Blocks.AIR.defaultBlockState(), 3);
                }
                int dy = y - Math.min(6, (x - 6) / 8);
                level.setBlock(new BlockPos(cx + x, dy - 1, cz + z), Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 3);
            }
            if (x % 8 == 0) {
                int dy = y - Math.min(6, (x - 6) / 8);
                level.setBlock(new BlockPos(cx + x, dy + 1, cz + 2), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
            }
        }

        // --- Sanctum: normal vanilla mobs, then the orb at the deepest point ---
        int sy = y - 6;
        int sx = cx + 56;
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                for (int h = 0; h <= 5; h++) {
                    level.setBlock(new BlockPos(sx + x, sy + h, cz + z), Blocks.AIR.defaultBlockState(), 3);
                }
                level.setBlock(new BlockPos(sx + x, sy - 1, cz + z), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
                if (Math.abs(x) == 7 || Math.abs(z) == 7) {
                    for (int h = 0; h <= 5; h++) {
                        level.setBlock(new BlockPos(sx + x, sy + h, cz + z), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                    }
                }
            }
        }
        setSpawner(level, new BlockPos(sx - 4, sy, cz - 4), EntityType.ZOMBIE);
        setSpawner(level, new BlockPos(sx - 4, sy, cz + 4), EntityType.SKELETON);
        setSpawner(level, new BlockPos(sx + 2, sy, cz - 4), EntityType.SPIDER);
        setSpawner(level, new BlockPos(sx + 2, sy, cz + 4), EntityType.CAVE_SPIDER);
        level.setBlock(new BlockPos(sx + 6, sy, cz), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx + 6, sy + 1, cz),
                ModRegistry.SOUL_PEDESTAL.get().defaultBlockState().setValue(SoulPedestalBlock.ACTIVATED, false), 3);
        level.setBlock(new BlockPos(sx + 5, sy + 1, cz), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
    }

    private static void setSpawner(ServerLevel level, BlockPos pos, EntityType<?> type) {
        level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 3);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SpawnerBlockEntity spawner) {
            spawner.getSpawner().setEntityId(type, level, level.getRandom(), pos);
            spawner.setChanged();
        }
    }

    private HeroGrottoGenerator() {
    }
}
