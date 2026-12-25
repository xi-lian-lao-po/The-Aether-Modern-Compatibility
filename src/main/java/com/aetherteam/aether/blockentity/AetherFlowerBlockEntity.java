// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：blockentity/AetherFlowerBlockEntity.java）
package com.aetherteam.aether.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AetherFlowerBlockEntity extends BlockEntity {
    public AetherFlowerBlockEntity(BlockPos pos, BlockState blockState) {
        super(AetherBlockEntityTypes.FLOWER.get(), pos, blockState);
    }
}
