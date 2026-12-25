// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/zanite/ZanitePickaxeItem.java）
package com.aetherteam.aether.item.tools.zanite;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.ZaniteTool;
import net.minecraft.world.item.Item;

/**
 * 紫晶镐。
 */
public class ZanitePickaxeItem extends Item implements ZaniteTool {
    public ZanitePickaxeItem(Item.Properties properties) {
        super(properties.pickaxe(AetherItemTiers.ZANITE, 1.0F, -2.8F));
    }
}
