// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/ZombifiedPiglinAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ZombifiedPiglin.class)
public interface ZombifiedPiglinAccessor {
    @Invoker
    void callAlertOthers();
}
