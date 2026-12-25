// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/gravitite/GravititeShovelItem.java）
package com.aetherteam.aether.item.tools.gravitite;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.GravititeTool;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.UseOnContext;

/**
 * 重力矿铲。
 */
public class GravititeShovelItem extends ShovelItem implements GravititeTool {
    public GravititeShovelItem(Item.Properties properties) {
        super(AetherItemTiers.GRAVITITE, 1.5F, -3.0F, properties);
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
