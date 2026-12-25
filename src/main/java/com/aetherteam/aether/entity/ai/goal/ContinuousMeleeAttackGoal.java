// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/ai/goal/ContinuousMeleeAttackGoal.java）
package com.aetherteam.aether.entity.ai.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class ContinuousMeleeAttackGoal extends MeleeAttackGoal {
    private final double speedModifier;

    public ContinuousMeleeAttackGoal(PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
        this.speedModifier = speedModifier;
    }

    @Override
    public boolean canUse() {
        if (!super.canUse()) {
            LivingEntity target = this.mob.getTarget();
            if (target != null) {
                this.mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), this.speedModifier);
            }
            return false;
        }
        return true;
    }
}
