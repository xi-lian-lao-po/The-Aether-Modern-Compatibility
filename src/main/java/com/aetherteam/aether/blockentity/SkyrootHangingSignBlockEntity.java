// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：blockentity/SkyrootHangingSignBlockEntity.java）
package com.aetherteam.aether.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SkyrootHangingSignBlockEntity extends HangingSignBlockEntity {
    public SkyrootHangingSignBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<SkyrootHangingSignBlockEntity> getType() {
        return AetherBlockEntityTypes.SKYROOT_HANGING_SIGN.get();
    }
}
