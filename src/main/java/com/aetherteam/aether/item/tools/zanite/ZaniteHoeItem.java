// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/zanite/ZaniteHoeItem.java）
package com.aetherteam.aether.item.tools.zanite;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.ZaniteTool;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;

/**
 * 紫晶锄。
 */
public class ZaniteHoeItem extends HoeItem implements ZaniteTool {
    public ZaniteHoeItem(Item.Properties properties) {
        super(AetherItemTiers.ZANITE, -2.0F, -1.0F, properties);
    }
}
