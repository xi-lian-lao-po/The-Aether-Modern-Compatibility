// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/BaseSpawnerAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.SpawnData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BaseSpawner.class)
public interface BaseSpawnerAccessor {
    @Accessor("nextSpawnData")
    SpawnData aether$getNextSpawnData();
}
