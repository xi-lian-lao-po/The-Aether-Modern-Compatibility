// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/ServerLevelAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerLevel.class)
public interface ServerLevelAccessor {
    @Accessor("serverLevelData")
    ServerLevelData aether$getServerLevelData();

    @Mutable
    @Accessor("serverLevelData")
    void aether$setServerLevelData(ServerLevelData serverLevelData);
}
