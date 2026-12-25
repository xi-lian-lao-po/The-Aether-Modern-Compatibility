// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/projectile/crystal/ThunderCrystal.java）
package com.aetherteam.aether.entity.projectile.crystal;

import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.client.particle.AetherParticleTypes;
import com.aetherteam.aether.data.resources.registries.AetherDamageTypes;
import com.aetherteam.aether.entity.EntityUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class ThunderCrystal extends AbstractCrystal {

    private Entity target;

    public ThunderCrystal(EntityType<? extends ThunderCrystal> entityType, Level level) {
        super(entityType, level);
    }

    public ThunderCrystal(EntityType<? extends ThunderCrystal> entityType, Level level, Entity shooter, Entity target) {
        super(entityType, level);
        this.setOwner(shooter);
        this.target = target;
        this.setPos(shooter.getX(), shooter.getEyeY(), shooter.getZ());
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (result.getEntity() instanceof LivingEntity livingTarget && livingTarget != this.getOwner() && this.level() instanceof ServerLevel serverLevel) {
            livingTarget.hurtServer(serverLevel, AetherDamageTypes.indirectEntityDamageSource(serverLevel, AetherDamageTypes.THUNDER_CRYSTAL, this, this.getOwner()), 5.0F);
            this.knockback(0.1, this.position().subtract(livingTarget.position()));
            livingTarget.knockback(0.25, this.getX() - livingTarget.getX(), this.getZ() - livingTarget.getZ());
        }
    }

    @Override
    public void tickMovement() {
        if (!this.level().isClientSide()) {
            if (this.target == null || !this.target.isAlive() || this.getOwner() == null || !this.getOwner().isAlive()) {
                if (this.getImpactExplosionSoundEvent() != null) {
                    this.playSound(this.getImpactExplosionSoundEvent(), 1.0F, 1.0F);
                }
                this.discard();
            } else {
                if (this.ticksInAir > this.getLifeSpan()) {
                    if (this.target != null && this.target.isAlive()) {
                        EntityUtil.summonLightningFromProjectile(this);
                    }
                    if (this.getImpactExplosionSoundEvent() != null) {
                        this.playSound(this.getImpactExplosionSoundEvent(), 1.0F, 1.0F);
                    }
                } else {
                    Vec3 motion = this.getDeltaMovement().scale(0.9);
                    Vec3 targetMotion = new Vec3(this.target.getX() - this.getX(), (this.target.getEyeY() - 0.1) - this.getY(), this.target.getZ() - this.getZ()).normalize();
                    this.setDeltaMovement(motion.add(targetMotion.scale(0.02)));
                }
            }
        }
        this.applyEffectsFromBlocks();
        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x(), this.getY() + motion.y(), this.getZ() + motion.z());
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getSourcePosition() != null) {
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 15, 0.2, 0.2, 0.2, 0.0);
            this.knockback(0.15 + amount / 8, this.position().subtract(source.getSourcePosition()));
        }
        this.ticksInAir += (int) (amount * 10);
        return true;
    }

    public void knockback(double strength, Vec3 target) {
        this.needsSync = true;
        Vec3 vec3 = this.getDeltaMovement();
        Vec3 vec31 = target.normalize().scale(strength);
        this.setDeltaMovement(vec3.x() / 2.0 + vec31.x(), vec3.y() / 2 + vec31.y(), vec3.z() / 2.0 + vec31.z());
    }

    @Override
    public void checkDespawn() {
        if (this.level().getDifficulty() == Difficulty.PEACEFUL) {
            this.discard();
        }
    }

    @Override
    protected ParticleOptions getExplosionParticle() {
        return AetherParticleTypes.FROZEN.get();
    }

    @Nullable
    @Override
    protected SoundEvent getImpactExplosionSoundEvent() {
        return AetherSoundEvents.ENTITY_THUNDER_CRYSTAL_EXPLODE.get();
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.target != null) {
            output.putInt("Target", this.target.getId());
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        int targetId = input.getIntOr("Target", -1);
        if (targetId >= 0) {
            this.target = this.level().getEntity(targetId);
        }
    }
}
