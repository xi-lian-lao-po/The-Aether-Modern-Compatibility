// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：loot/AetherLootContexts.java）
package com.aetherteam.aether.loot;

import com.aetherteam.aether.mixin.mixins.common.accessor.LootContextParamSetsAccessor;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class AetherLootContexts {
    public static final ContextKeySet STRIPPING = LootContextParamSetsAccessor.callRegister("aether_stripping", (builder) -> builder.required(LootContextParams.TOOL).build());
}
