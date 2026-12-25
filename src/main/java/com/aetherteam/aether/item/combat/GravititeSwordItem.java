// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/GravititeSwordItem.java）
package com.aetherteam.aether.item.combat;

import com.aetherteam.aether.item.combat.abilities.weapon.GravititeWeapon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 重力矿剑。
 */
public class GravititeSwordItem extends Item implements GravititeWeapon {
    public GravititeSwordItem(Item.Properties properties) {
        super(properties.sword(AetherItemTiers.GRAVITITE, 3.0F, -2.4F));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        this.launchEntity(target, attacker);
        super.hurtEnemy(stack, target, attacker);
    }
}
