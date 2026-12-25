// 内置 Nitrogen 实体方块物品基类（供宝箱怪、宝箱与天根木床物品使用）
package com.aetherteam.aether.compat.nitrogen.item.block;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class EntityBlockItem extends BlockItem {
    private final BiFunction<BlockPos, BlockState, BlockEntity> blockEntityFactory;
    private BlockEntity cachedBlockEntity;

    public EntityBlockItem(Block block, BiFunction<BlockPos, BlockState, BlockEntity> blockEntityFactory, Properties properties) {
        super(block, properties);
        this.blockEntityFactory = blockEntityFactory;
    }

    public BlockEntity getBlockEntity() {
        if (this.cachedBlockEntity == null) {
            this.cachedBlockEntity = this.blockEntityFactory.apply(BlockPos.ZERO, this.getBlock().defaultBlockState());
        }
        return this.cachedBlockEntity;
    }
}
