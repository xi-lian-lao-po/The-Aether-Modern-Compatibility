// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/gravitite/GravititeHoeItem.java）
package com.aetherteam.aether.item.tools.gravitite;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.GravititeTool;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * 重力矿锄。
 */
public class GravititeHoeItem extends HoeItem implements GravititeTool {
    public GravititeHoeItem(Item.Properties properties) {
        super(AetherItemTiers.GRAVITITE, -3.0F, 0.0F, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!this.floatBlock(context)) {
            return super.useOn(context);
        } else {
            return InteractionResult.SUCCESS;
        }
    }
}
