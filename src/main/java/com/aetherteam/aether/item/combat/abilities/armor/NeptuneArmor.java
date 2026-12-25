// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/abilities/armor/NeptuneArmor.java）
package com.aetherteam.aether.item.combat.abilities.armor;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.item.EquipmentUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 海王套装水下加速效果。
 */
public interface NeptuneArmor {

    static void boostWaterSwimming(LivingEntity entity) {
        boolean inWaterOrBubble = entity.isInWater() || entity.level().getBlockState(entity.blockPosition()).is(Blocks.BUBBLE_COLUMN);
        if (EquipmentUtil.hasFullNeptuneSet(entity)) {
            if (inWaterOrBubble) {
                if (entity instanceof Player player) {
                    var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
                    float defaultBoost = boostWithDepthStrider(player);
                    data.setNeptuneSubmergeLength(Math.min(data.getNeptuneSubmergeLength() + 0.1, 1.0));
                    defaultBoost *= (float) data.getNeptuneSubmergeLength();
                    player.moveRelative(0.04F * defaultBoost, new Vec3(player.xxa, player.yya, player.zza));
                    if (player.isSwimming() || player.getDeltaMovement().y() > 0 || player.isCrouching()) {
                        player.move(MoverType.SELF, player.getDeltaMovement().multiply(0.0, defaultBoost, 0.0));
                    }
                } else {
                    float defaultBoost = boostWithDepthStrider(entity);
                    entity.moveRelative(0.04F * defaultBoost, new Vec3(entity.xxa, entity.yya, entity.zza));
                    if (entity.isSwimming() || entity.getDeltaMovement().y() > 0 || entity.isCrouching()) {
                        entity.move(MoverType.SELF, entity.getDeltaMovement().multiply(0.0, defaultBoost, 0.0));
                    }
                }
            }
        }
        if (!EquipmentUtil.hasFullNeptuneSet(entity) || !inWaterOrBubble) {
            if (entity instanceof Player player) {
                player.getData(AetherDataAttachments.AETHER_PLAYER).setNeptuneSubmergeLength(0.0);
            }
        }
    }

    private static float boostWithDepthStrider(LivingEntity entity) {
        float defaultBoost = 0.4F;
        float depthStriderModifier = Math.min(EnchantmentHelper.getEnchantmentLevel(entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.DEPTH_STRIDER), entity), 3.0F);
        if (depthStriderModifier > 0.0F) {
            defaultBoost += depthStriderModifier * 0.4F;
        }
        if (entity.isSwimming() && entity.getDeltaMovement().y() < 0) {
            defaultBoost *= 0.5F;
        }
        return defaultBoost;
    }
}
