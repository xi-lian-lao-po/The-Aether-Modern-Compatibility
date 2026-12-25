// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：loot/modifiers/GlovesLootModifier.java）
package com.aetherteam.aether.loot.modifiers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.List;
import java.util.Optional;

public class GlovesLootModifier extends LootModifier {
    public static final MapCodec<GlovesLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(ItemStackTemplate.CODEC.fieldOf("gloves").forGetter(modifier -> modifier.glovesStack))
            .and(Identifier.CODEC.fieldOf("armor_material").forGetter(modifier -> modifier.armorMaterial))
            .apply(instance, GlovesLootModifier::new));

    public final ItemStackTemplate glovesStack;
    public final Identifier armorMaterial;

    public GlovesLootModifier(LootItemCondition[] conditionsIn, ItemStackTemplate glovesStack, Identifier armorMaterial) {
        this(conditionsIn, IGlobalLootModifier.DEFAULT_PRIORITY, glovesStack, armorMaterial);
    }

    public GlovesLootModifier(LootItemCondition[] conditionsIn, int priority, ItemStackTemplate glovesStack, Identifier armorMaterial) {
        super(conditionsIn, priority);
        this.glovesStack = glovesStack;
        this.armorMaterial = armorMaterial;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> lootStacks, LootContext context) {
        Level level = context.getLevel();
        RandomSource randomSource = context.getRandom();
        Vec3 vec3 = context.getOptionalParameter(LootContextParams.ORIGIN);
        Entity entity = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (vec3 != null && entity != null) {
            BlockPos pos = BlockPos.containing(vec3);
            BlockEntity blockEntity = context.getLevel().getBlockEntity(pos);
            if (blockEntity instanceof BaseContainerBlockEntity) {
                // 通过 Equippable 装备资产键精确匹配原版及天境等模组的护甲材质
                List<ItemStack> armorItems = lootStacks.stream().filter(this::matchesArmorMaterial).toList();
                for (ItemStack armorStack : armorItems) {
                    if (randomSource.nextInt(4) < 1) {
                        ItemStack gloves = this.glovesStack.create();
                        int cost = 0;
                        boolean isTreasure = false;
                        for (Object2IntMap.Entry<Holder<Enchantment>> enchantmentInfo : armorStack.getAllEnchantments(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)).entrySet()) {
                            Holder<Enchantment> enchantment = enchantmentInfo.getKey();
                            int enchantmentValue = enchantmentInfo.getIntValue();
                            cost = Math.max(cost, enchantment.value().getMinCost(enchantmentValue));
                            if (!isTreasure) {
                                isTreasure = enchantment.is(EnchantmentTags.TREASURE);
                            }
                            if (gloves.isPrimaryItemFor(enchantment)) {
                                gloves.enchant(enchantment, enchantmentInfo.getIntValue());
                            }
                        }
                        if (!armorStack.getAllEnchantments(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)).isEmpty() && gloves.getAllEnchantments(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)).isEmpty()) {
                            EnchantmentHelper.enchantItem(randomSource, gloves, cost, level.registryAccess(), Optional.of(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.ON_RANDOM_LOOT)));
                        }
                        if (armorStack.getAllEnchantments(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)).isEmpty() || !gloves.getAllEnchantments(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)).isEmpty()) {
                            lootStacks.replaceAll((stack) -> stack.equals(armorStack) ? gloves : stack);
                        }
                    }
                }
            }
        }
        return lootStacks;
    }

    private boolean matchesArmorMaterial(ItemStack itemStack) {
        Equippable equippable = itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.assetId().isEmpty()) {
            return false;
        }
        return equippable.assetId().map(ResourceKey::identifier).filter(this.armorMaterial::equals).isPresent();
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return GlovesLootModifier.CODEC;
    }
}
