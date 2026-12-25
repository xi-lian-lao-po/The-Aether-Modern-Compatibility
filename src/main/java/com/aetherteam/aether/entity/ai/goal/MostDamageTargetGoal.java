// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/ai/goal/MostDamageTargetGoal.java）
package com.aetherteam.aether.entity.ai.goal;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Map;

public class MostDamageTargetGoal extends TargetGoal {
    private static final TargetingConditions HURT_BY_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting();

    private final Object2DoubleMap<LivingEntity> attackers = new Object2DoubleOpenHashMap<>();

    private int lastHurtTimestamp;

    @Nullable
    private LivingEntity primaryTarget;

    private final float calmDownRate;
    private int aiTicks;

    public MostDamageTargetGoal(Mob mob) {
        this(mob, 1.0F);
    }

    public MostDamageTargetGoal(Mob mob, float calmDownRate) {
        super(mob, true);
        this.setFlags(EnumSet.of(Flag.TARGET));
        this.calmDownRate = calmDownRate;
    }

    @Override
    public boolean canUse() {
        this.tickAggro();
        if (this.attackers.isEmpty()) {
            return false;
        }
        int mobTimestamp = this.mob.getLastHurtByMobTimestamp();
        LivingEntity lastAttacker = this.mob.getLastHurtByMob();
        if (lastAttacker != null && mobTimestamp != this.lastHurtTimestamp) {
            this.primaryTarget = this.getStrongestAttacker();
        }
        return this.primaryTarget != null;
    }

    @Override
    public boolean canContinueToUse() {
        this.tickAggro();
        return this.mob.getLastHurtByMobTimestamp() == this.lastHurtTimestamp && this.mob.getTarget() != null && !this.mob.getTarget().isDeadOrDying() && super.canContinueToUse();
    }

    @Override
    public void start() {
        this.mob.setTarget(this.primaryTarget);
        this.lastHurtTimestamp = this.mob.getLastHurtByMobTimestamp();
        super.start();
    }

    @Override
    public void stop() {
        this.primaryTarget = null;
        super.stop();
    }

    public void addAggro(LivingEntity attacker, double damage) {
        this.attackers.mergeDouble(attacker, damage, (Double::sum));
    }

    private void tickAggro() {
        if (++this.aiTicks >= 10) {
            this.aiTicks = 0;
            for (ObjectIterator<Object2DoubleMap.Entry<LivingEntity>> iterator = this.attackers.object2DoubleEntrySet().iterator(); iterator.hasNext(); ) {
                Map.Entry<LivingEntity, Double> entry = iterator.next();
                LivingEntity livingEntity = entry.getKey();
                Double oldAggro = entry.getValue();
                double aggro = oldAggro - this.calmDownRate;
                if (!livingEntity.isAlive() || (aggro <= 0 && !this.canAttack(livingEntity, HURT_BY_TARGETING)) || (livingEntity instanceof Player player && (player.isCreative() || player.isSpectator()))) {
                    iterator.remove();
                } else {
                    entry.setValue(aggro);
                }
            }
        }
    }

    @Nullable
    private LivingEntity getStrongestAttacker() {
        Map.Entry<LivingEntity, Double> entry = attackers.object2DoubleEntrySet().stream()
                .filter((entityEntry) -> this.canAttack(entityEntry.getKey(), HURT_BY_TARGETING))
                .max(Comparator.comparingDouble(Map.Entry::getValue)).orElse(null);
        if (entry == null) {
            return null;
        } else {
            return entry.getKey();
        }
    }

    @Nullable
    public LivingEntity getPrimaryTarget() {
        return this.primaryTarget;
    }
}
