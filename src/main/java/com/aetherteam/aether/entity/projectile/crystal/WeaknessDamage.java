// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/projectile/crystal/WeaknessDamage.java）
package com.aetherteam.aether.entity.projectile.crystal;

import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public interface WeaknessDamage {
    default void damageWithWeakness(AbstractCrystal crystal, LivingEntity livingEntity, RandomSource random) {
        livingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10));
        if (crystal.getImpactExplosionSoundEvent() != null) {
            crystal.level().playSound(null, crystal.getX(), crystal.getY(), crystal.getZ(), crystal.getImpactExplosionSoundEvent(), SoundSource.HOSTILE, 2.0F, random.nextFloat() - random.nextFloat() * 0.2F + 1.2F);
        }
        if (!crystal.level().isClientSide()) {
            crystal.discard();
        }
    }
}
