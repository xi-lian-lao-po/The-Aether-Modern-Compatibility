// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/abilities/ZaniteAccessory.java）
package com.aetherteam.aether.item.accessories.abilities;

import net.minecraft.world.item.ItemStack;

public interface ZaniteAccessory {

    static float handleMiningSpeed(float speed, ItemStack stack) {
        return speed * (1.4F + (((float) stack.getDamageValue()) / (((float) stack.getMaxDamage()) * 3.0F)));
    }
}
