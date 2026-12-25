// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：world/LevelUtil.java）
package com.aetherteam.aether.world;

import com.aetherteam.aether.AetherConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public final class LevelUtil {

    public static ResourceKey<Level> destinationDimension() {
        return ResourceKey.create(Registries.DIMENSION, Identifier.parse(AetherConfig.SERVER.portal_destination_dimension_ID.get()));
    }

    public static ResourceKey<Level> returnDimension() {
        return ResourceKey.create(Registries.DIMENSION, Identifier.parse(AetherConfig.SERVER.portal_return_dimension_ID.get()));
    }
}
