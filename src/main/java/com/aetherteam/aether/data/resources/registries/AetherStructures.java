// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：data/resources/registries/AetherStructures.java）
package com.aetherteam.aether.data.resources.registries;

import com.aetherteam.aether.Aether;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;

public class AetherStructures {
    public static final ResourceKey<Structure> LARGE_AERCLOUD = createKey("large_aercloud");
    public static final ResourceKey<Structure> BRONZE_DUNGEON = createKey("bronze_dungeon");
    public static final ResourceKey<Structure> SILVER_DUNGEON = createKey("silver_dungeon");
    public static final ResourceKey<Structure> GOLD_DUNGEON = createKey("gold_dungeon");

    private static ResourceKey<Structure> createKey(String name) {
        return ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(Aether.MODID, name));
    }
}
