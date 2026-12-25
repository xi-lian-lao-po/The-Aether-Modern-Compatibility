// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/AetherColorResolvers.java）
package com.aetherteam.aether.client;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.mixin.mixins.client.accessor.BlockColorsAccessor;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AetherColorResolvers {
    private static final int AETHER_GRASS_COLOR = 0xB1FFCB;
    private static final int ENCHANTED_GRASS_COLOR = 0xFCEA64;

    public static void registerBlockColor(RegisterColorHandlersEvent.BlockTintSources event) {
        Map<Block, List<BlockTintSource>> map = new HashMap<>();
        Map<Block, List<BlockTintSource>> blockColors = ((BlockColorsAccessor) event.getBlockColors()).aether$getBlockColors();
        map.put(Blocks.SHORT_GRASS, blockColors.get(Blocks.SHORT_GRASS));
        map.put(Blocks.FERN, blockColors.get(Blocks.FERN));
        map.put(Blocks.TALL_GRASS, blockColors.get(Blocks.TALL_GRASS));
        map.put(Blocks.LARGE_FERN, blockColors.get(Blocks.LARGE_FERN));

        for (Map.Entry<Block, List<BlockTintSource>> entry : map.entrySet()) {
            List<BlockTintSource> original = entry.getValue();
            if (original == null || original.isEmpty()) {
                continue;
            }
            List<BlockTintSource> wrapped = new ArrayList<>(original.size());
            for (BlockTintSource delegate : original) {
                wrapped.add(new BlockTintSource() {
                    @Override
                    public int color(BlockState state) {
                        return delegate.color(state);
                    }

                    @Override
                    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                        BlockPos newPos = state.hasProperty(DoublePlantBlock.HALF) ? (state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos) : pos;
                        BlockPos baseBlock = newPos.below();
                        if (level.getBlockState(baseBlock).is(AetherTags.Blocks.ENCHANTED_GRASS)) {
                            return ENCHANTED_GRASS_COLOR;
                        } else if (level.getBlockState(baseBlock).is(AetherBlocks.AETHER_GRASS_BLOCK.get())) {
                            return AETHER_GRASS_COLOR;
                        }
                        return delegate.colorInWorld(state, level, pos);
                    }

                    @Override
                    public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                        return this.colorInWorld(state, level, pos);
                    }

                    @Override
                    public Set<Property<?>> relevantProperties() {
                        return delegate.relevantProperties();
                    }
                });
            }
            event.register(wrapped, entry.getKey());
        }
    }
}
