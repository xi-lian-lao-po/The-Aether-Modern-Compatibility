// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：block/construction/AerogelCulling.java）
package com.aetherteam.aether.block.construction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public interface AerogelCulling {

    default boolean shouldHideNeighboringAerogelFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
        if (neighborState.getBlock() instanceof AerogelCulling) {
            List<AABB> faceBounds = state.getBlockSupportShape(level, pos).getFaceShape(dir).toAabbs();
            List<AABB> neighborFaceBounds = neighborState.getBlockSupportShape(level, pos.offset(dir.getUnitVec3i())).getFaceShape(dir.getOpposite()).toAabbs();
            return faceBounds.equals(neighborFaceBounds);
        } else return neighborState.getBlock() instanceof AerogelWallBlock;
    }
}
