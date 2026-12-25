// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/gloves/LeatherGlovesItem.java）
package com.aetherteam.aether.item.accessories.gloves;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterials;

/**
 * 皮革手套。
 */
public class LeatherGlovesItem extends GlovesItem {
    public LeatherGlovesItem(double punchDamage, Properties properties) {
        super(ArmorMaterials.LEATHER, punchDamage, "leather_gloves", SoundEvents.ARMOR_EQUIP_LEATHER, properties);
    }
}
