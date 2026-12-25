// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：loot/functions/SpawnXP.java）
package com.aetherteam.aether.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SpawnXP extends LootItemConditionalFunction {
    public static final MapCodec<SpawnXP> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).apply(instance, SpawnXP::new));

    protected SpawnXP(List<LootItemCondition> conditions) {
        super(conditions);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        ServerLevel serverLevel = context.getLevel();
        Vec3 originVec = context.getOptionalParameter(LootContextParams.ORIGIN);
        if (originVec != null) {
            int randomNumber = (int) ((4 * serverLevel.getRandom().nextDouble()) + 6);
            while (randomNumber > 0) {
                int i = ExperienceOrb.getExperienceValue(randomNumber);
                randomNumber -= i;
                serverLevel.addFreshEntity(new ExperienceOrb(serverLevel, originVec.x(), originVec.y(), originVec.z(), i));
            }
        }
        // 26.1.2 战利品条目不再允许 minecraft:air，触发生成经验球后直接返回空物品堆避免产生额外掉落物
        return ItemStack.EMPTY;
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return LootItemConditionalFunction.simpleBuilder(SpawnXP::new);
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }
}
