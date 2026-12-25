// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/CandyCaneSwordItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import com.aetherteam.aether.item.combat.AetherItemTiers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 拐杖糖剑：攻击概率掉落拐杖糖。
 */
public class CandyCaneSwordItem extends Item {
    public CandyCaneSwordItem(Item.Properties properties) {
        super(properties.sword(AetherItemTiers.CANDY_CANE, 3.0F, -2.4F));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (EquipmentUtil.isFullStrength(attacker) && target.level() instanceof ServerLevel serverLevel) {
            if (!target.getType().builtInRegistryHolder().is(AetherTags.Entities.NO_CANDY_CANE_DROPS) && serverLevel.getRandom().nextBoolean()) {
                target.spawnAtLocation(serverLevel, AetherItems.CANDY_CANE.get());
            }
        }
        super.hurtEnemy(stack, target, attacker);
    }
}
