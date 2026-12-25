// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/LookAtPlayerGoalAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LookAtPlayerGoal.class)
public interface LookAtPlayerGoalAccessor {
    @Mutable
    @Accessor("lookAtContext")
    void aether$setLookAtContext(TargetingConditions lookAtContext);
}
