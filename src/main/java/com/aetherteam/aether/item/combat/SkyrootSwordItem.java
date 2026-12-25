// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/SkyrootSwordItem.java）
package com.aetherteam.aether.item.combat;

import com.aetherteam.aether.item.combat.abilities.weapon.SkyrootWeapon;
import net.minecraft.world.item.Item;

/**
 * 天根木剑。
 */
public class SkyrootSwordItem extends Item implements SkyrootWeapon {
    public SkyrootSwordItem(Item.Properties properties) {
        super(properties.sword(AetherItemTiers.SKYROOT, 3.0F, -2.4F));
    }
}
