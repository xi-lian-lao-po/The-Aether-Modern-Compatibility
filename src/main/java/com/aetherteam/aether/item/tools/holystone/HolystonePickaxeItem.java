// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/holystone/HolystonePickaxeItem.java）
package com.aetherteam.aether.item.tools.holystone;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.HolystoneTool;
import net.minecraft.world.item.Item;

/**
 * 圣石镐。
 */
public class HolystonePickaxeItem extends Item implements HolystoneTool {
    public HolystonePickaxeItem(Item.Properties properties) {
        super(properties.pickaxe(AetherItemTiers.HOLYSTONE, 1.0F, -2.8F));
    }
}
