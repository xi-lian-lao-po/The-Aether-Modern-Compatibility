// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：effect/InebriationEffect.java）
package com.aetherteam.aether.effect;

import com.aetherteam.aether.data.resources.registries.AetherDamageTypes;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/**
 * 眩晕毒（Inebriation）状态效果：周期造成伤害并干扰移动与视角。
 */
public class InebriationEffect extends MobEffect {
    private int effectDuration;
    private double rotationDirection, motionDirection;

    public InebriationEffect() {
        super(MobEffectCategory.HARMFUL, 5319035);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity livingEntity, int amplifier) {
        if (this.effectDuration % 50 == 0) {
            livingEntity.hurtServer(serverLevel, AetherDamageTypes.damageSource(serverLevel, AetherDamageTypes.INEBRIATION), 1.0F);
        }
        this.distractEntity(serverLevel, livingEntity);
        return true;
    }

    private void distractEntity(ServerLevel serverLevel, LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player player) || (!player.isCreative() && !player.isSpectator()) || !player.getAbilities().flying) {
            double gaussian = serverLevel.getRandom().nextGaussian();
            double newMotionDirection = 0.1 * gaussian;
            double newRotationDirection = (Math.PI / 4.0) * gaussian;

            this.motionDirection = 0.2 * newMotionDirection + 0.8 * this.motionDirection;
            livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().add(this.motionDirection, 0, this.motionDirection));

            this.rotationDirection = 0.125 * newRotationDirection + (1.0 - 0.125) * this.rotationDirection;
            livingEntity.setYRot((float) (livingEntity.getYRot() + this.rotationDirection));
            livingEntity.setXRot((float) (livingEntity.getXRot() + this.rotationDirection));
        }
        serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.PURPLE_DYE),
                livingEntity.getX(), livingEntity.getY() + livingEntity.getBbHeight() * 0.8, livingEntity.getZ(),
                1, 0.0, 0.0, 0.0, 0.0);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        this.effectDuration = duration;
        return true;
    }
}
