// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/LightningSwordItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import com.aetherteam.aether.item.combat.AetherItemTiers;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 闪电之剑：满蓄力攻击时在目标处召唤闪电。
 */
public class LightningSwordItem extends Item {
    public LightningSwordItem(Item.Properties properties) {
        super(properties.rarity(AetherItems.AETHER_LOOT).sword(AetherItemTiers.LIGHTNING, 3.0F, -2.4F));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (EquipmentUtil.isFullStrength(attacker)) {
            LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(attacker.level(), EntitySpawnReason.TRIGGERED);
            if (lightningBolt != null) {
                lightningBolt.getData(AetherDataAttachments.LIGHTNING_TRACKER).setOwner(attacker);
                lightningBolt.setPos(target.getX(), target.getY(), target.getZ());
                attacker.level().addFreshEntity(lightningBolt);
            }
        }
        super.hurtEnemy(stack, target, attacker);
    }
}
