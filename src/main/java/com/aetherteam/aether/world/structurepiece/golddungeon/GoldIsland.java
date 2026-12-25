// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：world/structurepiece/golddungeon/GoldIsland.java）
package com.aetherteam.aether.world.structurepiece.golddungeon;

import com.aetherteam.aether.world.structurepiece.AetherStructurePieceTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class GoldIsland extends GoldDungeonPiece {
    public GoldIsland(StructureTemplateManager manager, String name, BlockPos pos, Holder<StructureProcessorList> processors) {
        super(AetherStructurePieceTypes.GOLD_ISLAND.get(), manager, name, new StructurePlaceSettings(), pos, processors);
    }

    public GoldIsland(StructurePieceSerializationContext context, CompoundTag tag) {
        super(AetherStructurePieceTypes.GOLD_ISLAND.get(), context.registryAccess(), tag, context.structureTemplateManager(), resourceLocation -> new StructurePlaceSettings());
    }
}
