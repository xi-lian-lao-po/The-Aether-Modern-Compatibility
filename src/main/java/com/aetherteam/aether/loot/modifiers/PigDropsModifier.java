// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：loot/modifiers/PigDropsModifier.java）
package com.aetherteam.aether.loot.modifiers;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class PigDropsModifier extends LootModifier {
    public static final MapCodec<PigDropsModifier> CODEC = RecordCodecBuilder.mapCodec((instance) -> LootModifier.codecStart(instance).apply(instance, PigDropsModifier::new));

    public PigDropsModifier(LootItemCondition[] conditions) {
        this(conditions, IGlobalLootModifier.DEFAULT_PRIORITY);
    }

    public PigDropsModifier(LootItemCondition[] conditions, int priority) {
        super(conditions, priority);
    }

    @Override
    public ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> lootStacks, LootContext context) {
        Entity entity = context.getOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY);
        Entity target = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        ObjectArrayList<ItemStack> newStacks = new ObjectArrayList<>(lootStacks);
        if (entity instanceof LivingEntity livingEntity && target instanceof LivingEntity livingTarget) {
            if (EquipmentUtil.isFullStrength(livingEntity) && livingEntity.getMainHandItem().is(AetherItems.PIG_SLAYER.get()) && livingTarget.getType().builtInRegistryHolder().is(AetherTags.Entities.PIGS) && livingTarget.getRandom().nextInt(4) == 0) {
                for (ItemStack stack : lootStacks) {
                    if (stack.is(AetherTags.Items.PIG_DROPS)) {
                        newStacks.add(stack);
                    }
                }
            }
        }

        return newStacks;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return PigDropsModifier.CODEC;
    }
}
