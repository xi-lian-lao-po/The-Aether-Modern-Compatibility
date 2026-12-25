// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：block/construction/AerogelSlabBlock.java）
package com.aetherteam.aether.block.construction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;

public class AerogelSlabBlock extends SlabBlock implements AerogelCulling {
    public AerogelSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
        return AerogelCulling.super.shouldHideNeighboringAerogelFace(level, pos, state, neighborState, dir);
    }
}
