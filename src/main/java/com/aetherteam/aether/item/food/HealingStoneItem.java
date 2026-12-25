// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/food/HealingStoneItem.java）
package com.aetherteam.aether.item.food;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/**
 * 治疗石：食用后获得长时间生命恢复效果。
 */
public class HealingStoneItem extends Item {
    public HealingStoneItem(Item.Properties properties) {
        super(properties.rarity(Rarity.RARE).food(AetherFoods.HEALING_STONE, AetherFoods.HEALING_STONE_CONSUMABLE));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
