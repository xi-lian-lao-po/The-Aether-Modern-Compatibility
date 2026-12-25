// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：block/construction/SkyrootWallHangingSignBlock.java）
package com.aetherteam.aether.block.construction;

import com.aetherteam.aether.blockentity.SkyrootHangingSignBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

public class SkyrootWallHangingSignBlock extends WallHangingSignBlock {
    public SkyrootWallHangingSignBlock(WoodType type, Properties properties) {
        super(type, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SkyrootHangingSignBlockEntity(pos, state);
    }
}
