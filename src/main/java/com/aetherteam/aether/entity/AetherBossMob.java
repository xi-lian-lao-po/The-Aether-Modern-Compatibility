// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/AetherBossMob.java）
package com.aetherteam.aether.entity;

import com.aetherteam.aether.block.dungeon.DoorwayBlock;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.compat.nitrogen.entity.BossMob;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import java.util.function.Predicate;

public interface AetherBossMob<T extends Mob & AetherBossMob<T>> extends BossMob<T> {

    default void closeRoom() {
        this.getDungeon().modifyRoom((level, pos, state) -> {
            if (state.getBlock() instanceof DoorwayBlock) {
                return state.setValue(DoorwayBlock.INVISIBLE, false);
            } else {
                return null;
            }
        });
    }

    default void openRoom() {
        this.getDungeon().modifyRoom((level, pos, state) -> {
            if (state.getBlock() instanceof DoorwayBlock) {
                return state.setValue(DoorwayBlock.INVISIBLE, true);
            } else {
                return null;
            }
        });
    }

    default void evaporate(T entity, BlockPos min, BlockPos max, Predicate<BlockState> check) {
        if (entity.level() instanceof ServerLevel serverLevel && EventHooks.canEntityGrief(serverLevel, entity)) {
            for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
                if (entity.level().getBlockState(pos).getBlock() instanceof LiquidBlock && check.test(entity.level().getBlockState(pos))) {
                    entity.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                    this.evaporateEffects(entity, pos);
                } else if (!entity.level().getFluidState(pos).isEmpty() && entity.level().getBlockState(pos).hasProperty(BlockStateProperties.WATERLOGGED) && check.test(entity.level().getFluidState(pos).createLegacyBlock())) {
                    entity.level().setBlockAndUpdate(pos, entity.level().getBlockState(pos).setValue(BlockStateProperties.WATERLOGGED, false));
                    this.evaporateEffects(entity, pos);
                }
            }
        }
    }

    default void evaporateEffects(T entity, BlockPos pos) {
        EntityUtil.spawnRemovalParticles(entity.level(), pos);
        entity.level().playSound(null, pos, AetherSoundEvents.WATER_EVAPORATE.get(), SoundSource.BLOCKS, 0.5F, 2.6F + (entity.level().getRandom().nextFloat() - entity.level().getRandom().nextFloat()) * 0.8F);
    }

    default Pair<BlockPos, BlockPos> getDefaultBounds(T entity) {
        AABB boundingBox = entity.getBoundingBox();
        BlockPos min = BlockPos.containing(boundingBox.minX - 1, boundingBox.minY - 1, boundingBox.minZ - 1);
        BlockPos max = BlockPos.containing(Math.ceil(boundingBox.maxX - 1) + 1, Math.ceil(boundingBox.maxY - 1) + 1, Math.ceil(boundingBox.maxZ - 1) + 1);
        return Pair.of(min, max);
    }

    @Nullable
    Identifier getBossBarTexture();

    @Nullable
    Identifier getBossBarBackgroundTexture();

    @Nullable
    default Music getBossMusic() {
        return null;
    }
}
