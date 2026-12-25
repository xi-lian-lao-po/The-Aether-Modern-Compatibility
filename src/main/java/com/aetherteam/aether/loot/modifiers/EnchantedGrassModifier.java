// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：loot/modifiers/EnchantedGrassModifier.java）
package com.aetherteam.aether.loot.modifiers;

import com.aetherteam.aether.AetherTags;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;

public class EnchantedGrassModifier extends LootModifier {
    public static final MapCodec<EnchantedGrassModifier> CODEC = RecordCodecBuilder.mapCodec((instance) -> LootModifier.codecStart(instance)
            .and(ItemStackTemplate.CODEC.fieldOf("item").forGetter((modifier) -> modifier.item))
            .apply(instance, EnchantedGrassModifier::new));

    public final ItemStackTemplate item;

    public EnchantedGrassModifier(LootItemCondition[] conditions, ItemStackTemplate item) {
        this(conditions, IGlobalLootModifier.DEFAULT_PRIORITY, item);
    }

    public EnchantedGrassModifier(LootItemCondition[] conditions, int priority, ItemStackTemplate item) {
        super(conditions, priority);
        this.item = item;
    }

    @Override
    public ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> lootStacks, LootContext context) {
        Vec3 originVec = context.getOptionalParameter(LootContextParams.ORIGIN);
        if (originVec != null && context.getLevel().getBlockState(BlockPos.containing(originVec).below()).is(AetherTags.Blocks.ENCHANTED_GRASS)) {
            if (context.getRandom().nextBoolean()) {
                Optional<ItemStack> itemStack = lootStacks.stream().filter((stack) -> stack.is(this.item.item())).findFirst();
                itemStack.ifPresent(stack -> lootStacks.add(new ItemStack(stack.getItem(), 1)));
            }
        }
        return lootStacks;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return EnchantedGrassModifier.CODEC;
    }
}
