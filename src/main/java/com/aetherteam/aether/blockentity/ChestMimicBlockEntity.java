// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：blockentity/ChestMimicBlockEntity.java）
package com.aetherteam.aether.blockentity;

import com.aetherteam.aether.block.AetherBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ChestMimicBlockEntity extends BlockEntity {
    public ChestMimicBlockEntity() {
        super(AetherBlockEntityTypes.CHEST_MIMIC.get(), BlockPos.ZERO, AetherBlocks.CHEST_MIMIC.get().defaultBlockState());
    }

    public ChestMimicBlockEntity(BlockPos pos, BlockState state) {
        super(AetherBlockEntityTypes.CHEST_MIMIC.get(), pos, state);
    }
}
