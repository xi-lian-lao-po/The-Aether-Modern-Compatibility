// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/BeeAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.world.entity.animal.bee.Bee;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Bee.class)
public interface BeeAccessor {
    @Invoker
    int callGetCropsGrownSincePollination();

    @Invoker
    boolean callIsHiveValid();

    @Invoker
    void callIncrementNumCropsGrownSincePollination();
}
