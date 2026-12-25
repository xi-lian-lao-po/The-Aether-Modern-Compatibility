// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/abilities/ZaniteTool.java）
package com.aetherteam.aether.item.tools.abilities;

import com.aetherteam.aether.item.EquipmentUtil;
import net.minecraft.world.item.ItemStack;

public interface ZaniteTool {

    default float increaseSpeed(ItemStack stack, float speed) {
        return (float) EquipmentUtil.calculateZaniteBuff(stack, speed);
    }
}
