// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/monster/dungeon/boss/goal/SliderNearestAttackableTargetGoal.java）
package com.aetherteam.aether.entity.monster.dungeon.boss.goal;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

public class SliderNearestAttackableTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private final TargetingConditions sliderTargetConditions;

    public SliderNearestAttackableTargetGoal(Mob mob, Class<T> targetType, boolean mustSee) {
        this(mob, targetType, 10, mustSee, false, null);
    }

    public SliderNearestAttackableTargetGoal(Mob mob, Class<T> targetType, int randomInterval, boolean mustSee, boolean mustReach, @Nullable TargetingConditions.Selector targetPredicate) {
        super(mob, targetType, randomInterval, mustSee, mustReach, targetPredicate);
        this.sliderTargetConditions = TargetingConditions.forCombat().range(this.getFollowDistance()).ignoreLineOfSight().selector(targetPredicate);
    }

    @Override
    protected void findTarget() {
        ServerLevel serverLevel = getServerLevel(this.mob);
        TargetingConditions conditions = this.sliderTargetConditions.copy().range(this.getFollowDistance());
        if (this.targetType != Player.class && this.targetType != ServerPlayerCompat.CLASS) {
            List<T> entities = serverLevel.getEntitiesOfClass(this.targetType, this.getTargetSearchArea(this.getFollowDistance()), e -> conditions.test(serverLevel, this.mob, e));
            this.target = entities.stream().min(Comparator.comparingDouble(this.mob::distanceToSqr)).orElse(null);
        } else {
            List<Player> players = serverLevel.getEntitiesOfClass(Player.class, this.getTargetSearchArea(this.getFollowDistance()), p -> conditions.test(serverLevel, this.mob, p));
            this.target = players.stream().min(Comparator.comparingDouble(this.mob::distanceToSqr)).orElse(null);
        }
    }

    private static final class ServerPlayerCompat {
        static final Class<?> CLASS = net.minecraft.server.level.ServerPlayer.class;
    }
}
