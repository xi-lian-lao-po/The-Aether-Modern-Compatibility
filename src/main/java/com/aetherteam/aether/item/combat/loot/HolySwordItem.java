// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/HolySwordItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import com.aetherteam.aether.item.combat.AetherItemTiers;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 圣洁之剑：对亡灵生物造成高额额外伤害并消耗额外耐久。
 */
public class HolySwordItem extends Item {
    public HolySwordItem(Item.Properties properties) {
        super(properties.rarity(AetherItems.AETHER_LOOT).sword(AetherItemTiers.HOLY, 3.0F, -2.4F));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (EquipmentUtil.isFullStrength(attacker)) {
            if (target.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD) || target.isInvertedHealAndHarm()) {
                stack.hurtAndBreak(10, attacker, InteractionHand.MAIN_HAND);
            }
        }
        super.hurtEnemy(stack, target, attacker);
    }

    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        DamageSource damageSource = event.getSource();
        float damage = event.getNewDamage();
        if (canPerformAbility(target, damageSource)) {
            LivingEntity attacker = (LivingEntity) damageSource.getDirectEntity();
            ItemStack itemStack = attacker.getMainHandItem();
            float bonus = 8.25F;
            int smiteModifier = itemStack.getEnchantmentLevel(attacker.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SMITE));
            if (smiteModifier > 0) {
                bonus += (smiteModifier * 2.5F);
            }
            event.setNewDamage(damage + bonus);
        }
    }

    private static boolean canPerformAbility(LivingEntity target, DamageSource source) {
        if (source.getDirectEntity() instanceof LivingEntity attacker) {
            if (EquipmentUtil.isFullStrength(attacker)) {
                if (target.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD) || target.isInvertedHealAndHarm()) {
                    return attacker.getMainHandItem().is(AetherItems.HOLY_SWORD.get());
                }
            }
        }
        return false;
    }
}
