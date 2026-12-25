// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：world/placementmodifier/DungeonBlacklistFilter.java）
package com.aetherteam.aether.world.placementmodifier;

import com.aetherteam.aether.AetherTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.Structure;

public class DungeonBlacklistFilter extends PlacementFilter {
    public static final MapCodec<DungeonBlacklistFilter> CODEC = MapCodec.unit(DungeonBlacklistFilter::new);

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        if (!(context.getLevel() instanceof WorldGenRegion)) {
            return false;
        }
        StructureManager structureManager = context.getLevel().getLevel().structureManager();
        Registry<Structure> configuredStructureFeatureRegistry = context.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);
        var dungeonsTag = configuredStructureFeatureRegistry.get(AetherTags.Structures.DUNGEONS);
        if (dungeonsTag.isPresent()) {
            for (Holder<Structure> structure : dungeonsTag.get()) {
                if (structureManager.getStructureAt(pos, structure.value()).isValid()) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public PlacementModifierType<?> type() {
        return AetherPlacementModifiers.DUNGEON_BLACKLIST_FILTER.get();
    }
}
