// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：block/FreezingBehavior.java）
package com.aetherteam.aether.block;

import com.aetherteam.aether.event.FreezeEvent;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateRecipeUtil;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public interface FreezingBehavior<T> {

    int FLAG_SHELL = 1 | 2;

    int FLAG_VOLUME = 1 | 2 | 16;

    default int freezeBlocks(Level level, BlockPos origin, T source, float radius) {
        float radiusSq = radius * radius;

        int blocksFrozen = 0;

        for (int x = (int) radius; x >= 0; x--) {

            boolean firstXZ = true;
            for (int z = (int) radius; z >= 0; z--) {
                int xzLengthSq = x * x + z * z;

                if (xzLengthSq > radiusSq)
                    continue;

                blocksFrozen += this.quarters(level, origin, x, 0, z, source, firstXZ ? FLAG_SHELL : FLAG_VOLUME);
                firstXZ = false;

                boolean firstY = true;
                for (int y = (int) radius; y >= 0; y--) {

                    if (xzLengthSq + y * y > radiusSq)
                        continue;

                    int placementFlag = firstY ? FLAG_SHELL : FLAG_VOLUME;
                    blocksFrozen += this.quarters(level, origin, x, y, z, source, placementFlag);
                    blocksFrozen += this.quarters(level, origin, x, -y, z, source, placementFlag);
                    firstY = false;
                }
            }
        }

        return this.freezeFromRecipe(level, origin, origin, source, FLAG_SHELL) + blocksFrozen;
    }

    private int quarters(Level level, BlockPos origin, int dX, int dY, int dZ, T source, int flag) {
        return this.freezeFromRecipe(level, origin.offset(dX, dY, dZ), origin, source, flag)
                + this.freezeFromRecipe(level, origin.offset(-dZ, dY, dX), origin, source, flag)
                + this.freezeFromRecipe(level, origin.offset(-dX, dY, -dZ), origin, source, flag)
                + this.freezeFromRecipe(level, origin.offset(dZ, dY, -dX), origin, source, flag);
    }

    int freezeFromRecipe(Level level, BlockPos pos, BlockPos origin, T source, int flag);

    default int freezeBlockAt(Level level, BlockPos pos, BlockPos origin, BlockState oldBlockState, BlockState newBlockState, Optional<CacheableFunction> function, T source, int flag) {
        FreezeEvent event = this.onFreeze(level, pos, origin, oldBlockState, newBlockState, source);
        if (!event.isCanceled()) {
            level.setBlock(pos, newBlockState, flag);
            if (newBlockState.isRandomlyTicking()) {
                level.scheduleTick(pos, newBlockState.getBlock(), Mth.nextInt(level.getRandom(), 60, 120));
            }
            BlockStateRecipeUtil.executeFunction(level, pos, function);
            return 1;
        }
        return 0;
    }

    FreezeEvent onFreeze(LevelAccessor level, BlockPos pos, BlockPos origin, BlockState oldBlockState, BlockState newBlockState, T source);
}
