// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/client/accessor/BlockColorsAccessor.java）
package com.aetherteam.aether.mixin.mixins.client.accessor;

import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;

@Mixin(BlockColors.class)
public interface BlockColorsAccessor {
    @Accessor("sources")
    Map<Block, List<BlockTintSource>> aether$getBlockColors();
}
