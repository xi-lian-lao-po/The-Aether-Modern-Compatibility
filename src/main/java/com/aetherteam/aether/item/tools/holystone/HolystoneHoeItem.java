// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/holystone/HolystoneHoeItem.java）
package com.aetherteam.aether.item.tools.holystone;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.HolystoneTool;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;

/**
 * 圣石锄。
 */
public class HolystoneHoeItem extends HoeItem implements HolystoneTool {
    public HolystoneHoeItem(Item.Properties properties) {
        super(AetherItemTiers.HOLYSTONE, -1.0F, -2.0F, properties);
    }
}
