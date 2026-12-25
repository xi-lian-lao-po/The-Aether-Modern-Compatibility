// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/FlamingSwordItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import com.aetherteam.aether.item.combat.AetherItemTiers;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 烈焰之剑：点燃目标并受火焰附加增幅。
 */
public class FlamingSwordItem extends Item {
    public FlamingSwordItem(Item.Properties properties) {
        super(properties.rarity(AetherItems.AETHER_LOOT).sword(AetherItemTiers.FLAMING, 3.0F, -2.4F));
    }

    public static void onLivingDamage(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        DamageSource damageSource = event.getSource();
        handleFlamingSwordAbility(target, damageSource);
    }

    private static void handleFlamingSwordAbility(LivingEntity target, DamageSource source) {
        if (source.getDirectEntity() instanceof LivingEntity attacker) {
            if (EquipmentUtil.isFullStrength(attacker)) {
                ItemStack heldStack = attacker.getMainHandItem();
                if (heldStack.is(AetherItems.FLAMING_SWORD.get())) {
                    int defaultTime = 30;
                    int fireAspectModifier = EnchantmentHelper.getEnchantmentLevel(attacker.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FIRE_ASPECT), attacker);
                    if (fireAspectModifier > 0) {
                        defaultTime += (fireAspectModifier * 4);
                    }
                    target.igniteForSeconds(defaultTime);
                }
            }
        }
    }
}
