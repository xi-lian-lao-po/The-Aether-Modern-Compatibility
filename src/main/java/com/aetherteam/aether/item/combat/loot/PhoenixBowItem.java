// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/PhoenixBowItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.item.AetherItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 凤凰弓：射出炽焰箭矢并受火矢附魔延长燃烧时间。
 */
public class PhoenixBowItem extends BowItem {
    public PhoenixBowItem(Item.Properties properties) {
        super(properties.durability(384).rarity(AetherItems.AETHER_LOOT));
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectileStack, ItemStack weaponStack) {
        var data = arrow.getData(AetherDataAttachments.PHOENIX_ARROW);
        data.setPhoenixArrow(true);
        int defaultTime = 20;
        if (arrow.getOwner() instanceof LivingEntity livingEntity && EnchantmentHelper.getEnchantmentLevel(livingEntity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FLAME), livingEntity) > 0) {
            defaultTime = 40;
        }
        data.setFireTime(defaultTime);

        return super.customArrow(arrow, projectileStack, weaponStack);
    }
}
