// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：data/resources/registries/AetherBiomes.java）
package com.aetherteam.aether.data.resources.registries;

import com.aetherteam.aether.Aether;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public class AetherBiomes {
    public static final ResourceKey<Biome> SKYROOT_MEADOW = createKey("skyroot_meadow");
    public static final ResourceKey<Biome> SKYROOT_GROVE = createKey("skyroot_grove");
    public static final ResourceKey<Biome> SKYROOT_WOODLAND = createKey("skyroot_woodland");
    public static final ResourceKey<Biome> SKYROOT_FOREST = createKey("skyroot_forest");

    private static ResourceKey<Biome> createKey(String name) {
        return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(Aether.MODID, name));
    }
}
