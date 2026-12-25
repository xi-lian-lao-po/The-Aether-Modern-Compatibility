// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：loot/functions/DoubleDrops.java）
package com.aetherteam.aether.loot.functions;

import com.aetherteam.aether.item.tools.abilities.SkyrootTool;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class DoubleDrops extends LootItemConditionalFunction {
    public static final MapCodec<DoubleDrops> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).apply(instance, DoubleDrops::new));

    protected DoubleDrops(List<LootItemCondition> conditions) {
        super(conditions);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        Level level = context.getLevel();
        ItemInstance toolInstance = context.getOptionalParameter(LootContextParams.TOOL);
        ItemStack toolStack = toolInstance instanceof ItemStack s ? s : null;
        BlockState blockState = context.getOptionalParameter(LootContextParams.BLOCK_STATE);
        if (toolStack != null && toolStack.getItem() instanceof SkyrootTool skyrootTool) {
            return skyrootTool.doubleDrops(level, stack, toolStack, blockState);
        }
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return LootItemConditionalFunction.simpleBuilder(DoubleDrops::new);
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }
}
