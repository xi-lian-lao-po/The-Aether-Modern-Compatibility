// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/ai/goal/MoaFollowGoal.java）
package com.aetherteam.aether.entity.ai.goal;

import com.aetherteam.aether.entity.passive.Moa;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class MoaFollowGoal extends Goal {
    private static final TargetingConditions TEMP_TARGETING = TargetingConditions.forNonCombat().range(10.0).ignoreLineOfSight();
    private final TargetingConditions targetingConditions;
    private final Moa moa;
    private final double speedModifier;
    @Nullable
    private Player player;
    private int calmDown;
    private boolean isRunning;

    public MoaFollowGoal(Moa moa, double speedModifier) {
        this.moa = moa;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        this.targetingConditions = TEMP_TARGETING.copy().selector((livingEntity, level) -> livingEntity.getUUID().equals(this.moa.getFollowing()));
    }

    @Override
    public boolean canUse() {
        if (this.calmDown > 0) {
            --this.calmDown;
            return false;
        } else if (this.moa.level() instanceof ServerLevel serverLevel) {
            List<Player> players = serverLevel.getEntitiesOfClass(
                    Player.class,
                    this.moa.getBoundingBox().inflate(10.0),
                    p -> this.targetingConditions.test(serverLevel, this.moa, p)
            );
            this.player = players.stream().min(Comparator.comparingDouble(this.moa::distanceToSqr)).orElse(null);
            if (this.player != null) {
                if (this.moa.distanceToSqr(this.player) >= 6.25) {
                    this.moa.getMoveControl().setWantedPosition(this.player.getX(), this.player.getY(), this.player.getZ(), this.speedModifier);
                }
            }
            return this.player != null;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.isRunning = true;
    }

    @Override
    public void stop() {
        this.player = null;
        this.moa.getNavigation().stop();
        this.calmDown = reducedTickDelay(100);
        this.isRunning = false;
    }

    @Override
    public void tick() {
        if (this.player != null) {
            this.moa.getLookControl().setLookAt(this.player, (float) (this.moa.getMaxHeadYRot() + 20), (float) this.moa.getMaxHeadXRot());
            if (this.moa.distanceToSqr(this.player) < 6.25) {
                this.moa.getNavigation().stop();
            } else {
                this.moa.getNavigation().moveTo(this.player, this.speedModifier);
            }
        }
    }

    public boolean isRunning() {
        return this.isRunning;
    }
}
