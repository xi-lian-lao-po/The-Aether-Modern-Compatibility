// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/skyroot/SkyrootHoeItem.java）
package com.aetherteam.aether.item.tools.skyroot;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.SkyrootTool;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;

/**
 * 天根木锄。
 */
public class SkyrootHoeItem extends HoeItem implements SkyrootTool {
    public SkyrootHoeItem(Item.Properties properties) {
        super(AetherItemTiers.SKYROOT, 0.0F, -3.0F, properties);
    }
}
