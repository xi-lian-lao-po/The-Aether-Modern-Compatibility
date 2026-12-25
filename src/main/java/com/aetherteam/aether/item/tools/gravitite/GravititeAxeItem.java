// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/gravitite/GravititeAxeItem.java）
package com.aetherteam.aether.item.tools.gravitite;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.GravititeTool;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * 重力矿斧。
 */
public class GravititeAxeItem extends AxeItem implements GravititeTool {
    public GravititeAxeItem(Item.Properties properties) {
        super(AetherItemTiers.GRAVITITE, 5.0F, -3.0F, properties);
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
