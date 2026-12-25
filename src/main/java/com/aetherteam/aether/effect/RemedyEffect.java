// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：effect/RemedyEffect.java）
package com.aetherteam.aether.effect;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 解毒（Remedy）状态效果：移除眩晕毒并记录起始持续时间。
 */
public class RemedyEffect extends MobEffect {
    private int effectDuration;

    public RemedyEffect() {
        super(MobEffectCategory.BENEFICIAL, 5031241);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity livingEntity, int amplifier) {
        if (livingEntity instanceof Player player) {
            var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
            if (data.getRemedyStartDuration() <= 0) {
                data.setSynched(player.getId(), INBTSynchable.Direction.CLIENT, "setRemedyStartDuration", this.effectDuration);
            }
        }
        if (livingEntity.hasEffect(AetherEffects.INEBRIATION)) {
            livingEntity.removeEffect(AetherEffects.INEBRIATION);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        this.effectDuration = duration;
        return true;
    }
}
