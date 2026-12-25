// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/LootContextParamSetsAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.Consumer;

@Mixin(LootContextParamSets.class)
public interface LootContextParamSetsAccessor {
    @Invoker
    static ContextKeySet callRegister(String registryName, Consumer<ContextKeySet.Builder> builderConsumer) {
        throw new AssertionError();
    }
}
