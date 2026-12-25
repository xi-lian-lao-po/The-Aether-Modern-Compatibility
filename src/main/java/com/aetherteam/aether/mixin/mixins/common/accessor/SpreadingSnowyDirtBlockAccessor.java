// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/SpreadingSnowyDirtBlockAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SpreadingSnowyBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SpreadingSnowyBlock.class)
public interface SpreadingSnowyDirtBlockAccessor {
    @Invoker("canStayAlive")
    static boolean callCanBeGrass(BlockState state, LevelReader levelReader, BlockPos pos) {
        throw new AssertionError();
    }

    @Invoker
    static boolean callCanPropagate(BlockState state, LevelReader level, BlockPos pos) {
        throw new AssertionError();
    }
}
