// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/skyroot/SkyrootPickaxeItem.java）
package com.aetherteam.aether.item.tools.skyroot;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.SkyrootTool;
import net.minecraft.world.item.Item;

/**
 * 天根木镐。
 */
public class SkyrootPickaxeItem extends Item implements SkyrootTool {
    public SkyrootPickaxeItem(Item.Properties properties) {
        super(properties.pickaxe(AetherItemTiers.SKYROOT, 1.0F, -2.8F));
    }
}
