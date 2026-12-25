// 天境 I 26.1.2 迁移源码（还原 1.21.1 原版 FlyingMob 飞行实体基类，因 26.1.2 移除 FlyingMob）
package com.aetherteam.aether.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 飞行生物基类，还原 1.21.1 {@code net.minecraft.world.entity.FlyingMob} 的物理移动、
 * 免疫摔落伤害与不可攀爬行为。
 */
public abstract class AetherFlyingMob extends Mob {
    protected AetherFlyingMob(EntityType<? extends AetherFlyingMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isLocalInstanceAuthoritative()) {
            if (this.isInWater()) {
                this.moveRelative(0.02F, travelVector);
                this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
            } else if (this.isInLava()) {
                this.moveRelative(0.02F, travelVector);
                this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
            } else {
                BlockPos ground = this.getBlockPosBelowThatAffectsMyMovement();
                float friction = 0.91F;
                if (this.onGround()) {
                    friction = this.level().getBlockState(ground).getFriction(this.level(), ground, this) * 0.91F;
                }
                float speedScale = 0.16277137F / (friction * friction * friction);
                this.moveRelative(this.onGround() ? 0.1F * speedScale : 0.02F, travelVector);
                this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(friction));
            }
        }
        this.calculateEntityAnimation(false);
    }

    @Override
    public boolean onClimbable() {
        return false;
    }
}
