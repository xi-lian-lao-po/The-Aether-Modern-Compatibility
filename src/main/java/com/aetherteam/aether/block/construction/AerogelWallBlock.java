// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：block/construction/AerogelWallBlock.java）
package com.aetherteam.aether.block.construction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class AerogelWallBlock extends WallBlock {
    private static final Map<Direction, EnumProperty<WallSide>> WALL_SIDES_BY_DIRECTION = new EnumMap<>(Direction.class);

    static {
        WALL_SIDES_BY_DIRECTION.put(Direction.NORTH, NORTH);
        WALL_SIDES_BY_DIRECTION.put(Direction.SOUTH, SOUTH);
        WALL_SIDES_BY_DIRECTION.put(Direction.EAST, EAST);
        WALL_SIDES_BY_DIRECTION.put(Direction.WEST, WEST);
    }

    public AerogelWallBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    protected boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
        if (adjacentBlockState.is(this)) {
            if (side.getAxis().isHorizontal()) {

                WallSide ourHeight = state.getValue(WALL_SIDES_BY_DIRECTION.get(side));
                WallSide theirHeight = adjacentBlockState.getValue(WALL_SIDES_BY_DIRECTION.get(side.getOpposite()));
                return ourHeight.ordinal() <= theirHeight.ordinal();
            } else {

                return !state.getValue(UP) || adjacentBlockState.getValue(UP);
            }
        }
        return super.skipRendering(state, adjacentBlockState, side);
    }
}
