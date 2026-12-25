// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/abilities/weapon/HolystoneWeapon.java）
package com.aetherteam.aether.item.combat.abilities.weapon;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/**
 * 圣石武器攻击时概率掉落神能晶石碎片。
 */
public interface HolystoneWeapon {

    default void dropAmbrosium(LivingEntity target, LivingEntity attacker) {
        if (EquipmentUtil.isFullStrength(attacker) && target.level() instanceof ServerLevel serverLevel) {
            if (!target.getType().builtInRegistryHolder().is(AetherTags.Entities.NO_AMBROSIUM_DROPS) && serverLevel.getRandom().nextInt(25) == 0) {
                target.spawnAtLocation(serverLevel, AetherItems.AMBROSIUM_SHARD.get());
            }
        }
    }
}
