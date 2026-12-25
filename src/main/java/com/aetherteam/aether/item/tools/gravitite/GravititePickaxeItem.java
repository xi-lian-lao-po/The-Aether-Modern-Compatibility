// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/gravitite/GravititePickaxeItem.java）
package com.aetherteam.aether.item.tools.gravitite;

import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.item.tools.abilities.GravititeTool;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * 重力矿镐。
 */
public class GravititePickaxeItem extends Item implements GravititeTool {
    public GravititePickaxeItem(Item.Properties properties) {
        super(properties.pickaxe(AetherItemTiers.GRAVITITE, 1.0F, -2.8F));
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
