// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/monster/dungeon/Sentry.java）
package com.aetherteam.aether.entity.monster.dungeon;

import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.client.AetherSoundEvents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import java.util.EnumSet;

public class Sentry extends Slime {
    private static final EntityDataAccessor<Boolean> DATA_AWAKE_ID = SynchedEntityData.defineId(Sentry.class, EntityDataSerializers.BOOLEAN);

    private float timeSpotted = 0.0F;

    public Sentry(EntityType<? extends Sentry> type, Level level) {
        super(type, level);
        this.moveControl = new SentryMoveControl(this);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SentryFloatGoal(this));
        this.goalSelector.addGoal(2, new SentryAttackGoal(this));
        this.goalSelector.addGoal(3, new SentryRandomDirectionGoal(this));
        this.goalSelector.addGoal(5, new SentryKeepOnJumpingGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (entity, level) -> Math.abs(entity.getY() - this.getY()) <= 4.0));
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.6)
                .add(Attributes.ATTACK_DAMAGE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AWAKE_ID, false);
    }

    @Override
    public void tick() {
        if (this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 8.0, EntitySelector.NO_SPECTATORS) != null) {
            if (!this.isAwake()) {
                if (this.timeSpotted >= 24) {
                    this.setAwake(true);
                }
                this.timeSpotted++;
            }
        } else {
            this.setAwake(false);
        }
        super.tick();
    }

    @Override
    public void jumpFromGround() {
        if (this.isAwake()) {
            super.jumpFromGround();
        }
    }

    @Override
    public void push(Entity entity) {
        super.push(entity);
        if (entity instanceof LivingEntity livingEntity && !(entity instanceof Sentry)) {
            this.explodeAt(livingEntity);
        }
    }

    @Override
    public void playerTouch(Player player) {
        if (EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) {
            this.explodeAt(player);
        }
    }

    protected void explodeAt(LivingEntity entity) {
        DamageSource damageSource = this.damageSources().mobAttack(this);
        if (this.level() instanceof ServerLevel level && this.distanceToSqr(entity) < 1.5 && this.isAwake() && this.hasLineOfSight(entity) && entity.hurtServer(level, damageSource, 1.0F) && this.tickCount > 20 && this.isAlive()) {
            entity.push(0.3, 0.4, 0.3);
            level.explode(this, this.getX(), this.getY(), this.getZ(), 1.0F, Level.ExplosionInteraction.MOB);
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.2F * (this.getRandom().nextFloat() - this.getRandom().nextFloat()) + 1);
            level.broadcastEntityEvent(this, (byte) 70);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(), 1, 0.0, 0.0, 0.0, 0.5);
            EnchantmentHelper.doPostAttackEffects(level, entity, damageSource);
            this.discard();
        }
    }

    public boolean isAwake() {
        return this.getEntityData().get(DATA_AWAKE_ID);
    }

    public void setAwake(boolean awake) {
        this.getEntityData().set(DATA_AWAKE_ID, awake);
    }

    @Override
    public void setSize(int size, boolean resetHealth) {
    }

    @Override
    protected ParticleOptions getParticleType() {
        return new BlockParticleOption(ParticleTypes.BLOCK, AetherBlocks.SENTRY_STONE.get().defaultBlockState());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return AetherSoundEvents.ENTITY_SENTRY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AetherSoundEvents.ENTITY_SENTRY_DEATH.get();
    }

    @Override
    protected SoundEvent getSquishSound() {
        return AetherSoundEvents.ENTITY_SENTRY_JUMP.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AetherSoundEvents.ENTITY_SENTRY_AMBIENT.get();
    }

    @Override
    protected SoundEvent getJumpSound() {
        return AetherSoundEvents.ENTITY_SENTRY_SQUISH.get();
    }

    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 70) {
            for (int i = 0; i < 40; i++) {
                double x = this.getX() + (this.getRandom().nextFloat() * 0.25);
                double y = this.getY() + 0.5;
                double z = this.getZ() + (this.getRandom().nextFloat() * 0.25);
                float f1 = this.getRandom().nextFloat() * 360.0F;
                this.level().addParticle(ParticleTypes.POOF, x, y, z, -Math.sin(Mth.DEG_TO_RAD * f1) * 0.75, 0.125, Math.cos(Mth.DEG_TO_RAD * f1) * 0.75);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    static class SentryMoveControl extends MoveControl {
        private float yRot;
        private int jumpDelay;
        private final Sentry sentry;
        private boolean isAggressive;

        public SentryMoveControl(Sentry sentry) {
            super(sentry);
            this.sentry = sentry;
            this.yRot = 180.0F * sentry.getYRot() / (float) Math.PI;
        }

        public void setDirection(float yRot, boolean isAggressive) {
            this.yRot = yRot;
            this.isAggressive = isAggressive;
        }

        public void setWantedMovement(double speedModifier) {
            this.speedModifier = speedModifier;
            this.operation = MoveControl.Operation.MOVE_TO;
        }

        @Override
        public void tick() {
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), this.yRot, 90.0F));
            this.mob.yHeadRot = this.mob.getYRot();
            this.mob.yBodyRot = this.mob.getYRot();
            if (this.operation != MoveControl.Operation.MOVE_TO) {
                this.mob.setZza(0.0F);
            } else {
                this.operation = MoveControl.Operation.WAIT;
                if (this.mob.onGround()) {
                    this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                    if (this.jumpDelay-- <= 0) {
                        this.jumpDelay = this.sentry.getJumpDelay();
                        if (this.isAggressive) {
                            this.jumpDelay /= 3;
                        }
                        this.sentry.getJumpControl().jump();
                        if (this.sentry.doPlayJumpSound()) {
                            float pitch = ((this.sentry.getRandom().nextFloat() - this.sentry.getRandom().nextFloat()) * 0.2F + 1.0F) * (this.sentry.isTiny() ? 1.4F : 0.8F);
                            this.sentry.playSound(this.sentry.getJumpSound(), this.sentry.getSoundVolume(), pitch);
                        }
                    } else {
                        this.sentry.xxa = 0.0F;
                        this.sentry.zza = 0.0F;
                        this.mob.setSpeed(0.0F);
                    }
                } else {
                    this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                }
            }
        }
    }

    static class SentryAttackGoal extends Goal {
        private final Sentry sentry;
        private int growTiredTimer;

        public SentryAttackGoal(Sentry sentry) {
            this.sentry = sentry;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.sentry.getTarget();
            if (!this.sentry.isAwake() || target == null) {
                return false;
            }
            return this.sentry.canAttack(target) && this.sentry.getMoveControl() instanceof SentryMoveControl;
        }

        @Override
        public void start() {
            this.growTiredTimer = reducedTickDelay(300);
            super.start();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.sentry.getTarget();
            if (!this.sentry.isAwake() || target == null) {
                return false;
            }
            return this.sentry.canAttack(target) && --this.growTiredTimer > 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.sentry.getTarget();
            if (target != null) {
                this.sentry.lookAt(target, 10.0F, 10.0F);
            }
            if (this.sentry.getMoveControl() instanceof SentryMoveControl moveControl) {
                moveControl.setDirection(this.sentry.getYRot(), this.sentry.isDealsDamage());
            }
        }
    }

    static class SentryFloatGoal extends Goal {
        private final Sentry sentry;

        public SentryFloatGoal(Sentry sentry) {
            this.sentry = sentry;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
            sentry.getNavigation().setCanFloat(true);
        }

        @Override
        public boolean canUse() {
            return this.sentry.isAwake() && (this.sentry.isInWater() || this.sentry.isInLava()) && this.sentry.getMoveControl() instanceof SentryMoveControl;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.sentry.getRandom().nextFloat() < 0.8F) {
                this.sentry.getJumpControl().jump();
            }
            if (this.sentry.getMoveControl() instanceof SentryMoveControl moveControl) {
                moveControl.setWantedMovement(1.2);
            }
        }
    }

    static class SentryKeepOnJumpingGoal extends Goal {
        private final Sentry sentry;

        public SentryKeepOnJumpingGoal(Sentry sentry) {
            this.sentry = sentry;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.sentry.isAwake() && !this.sentry.isPassenger();
        }

        @Override
        public void tick() {
            if (this.sentry.getMoveControl() instanceof SentryMoveControl moveControl) {
                moveControl.setWantedMovement(1.0);
            }
        }
    }

    static class SentryRandomDirectionGoal extends Goal {
        private final Sentry sentry;
        private float chosenDegrees;
        private int nextRandomizeTime;

        public SentryRandomDirectionGoal(Sentry sentry) {
            this.sentry = sentry;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.sentry.isAwake()
                && this.sentry.getTarget() == null
                && (this.sentry.onGround() || this.sentry.isInWater() || this.sentry.isInLava() || this.sentry.hasEffect(MobEffects.LEVITATION))
                && this.sentry.getMoveControl() instanceof SentryMoveControl;
        }

        @Override
        public void tick() {
            if (--this.nextRandomizeTime <= 0) {
                this.nextRandomizeTime = this.adjustedTickDelay(40 + this.sentry.getRandom().nextInt(60));
                this.chosenDegrees = this.sentry.getRandom().nextInt(360);
            }
            if (this.sentry.getMoveControl() instanceof SentryMoveControl moveControl) {
                moveControl.setDirection(this.chosenDegrees, false);
            }
        }
    }
}
