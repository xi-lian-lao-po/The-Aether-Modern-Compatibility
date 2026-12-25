// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：data/resources/registries/AetherDataMaps.java）
package com.aetherteam.aether.data.resources.registries;

import com.aetherteam.aether.Aether;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;

public class AetherDataMaps {
    public static final DataMapType<Item, FurnaceFuel> ALTAR_FUEL = DataMapType.builder(Identifier.fromNamespaceAndPath(Aether.MODID, "altar_fuel"), Registries.ITEM, FurnaceFuel.CODEC).synced(FurnaceFuel.BURN_TIME_CODEC, false).build();
    public static final DataMapType<Item, FurnaceFuel> FREEZER_FUEL = DataMapType.builder(Identifier.fromNamespaceAndPath(Aether.MODID, "freezer_fuel"), Registries.ITEM, FurnaceFuel.CODEC).synced(FurnaceFuel.BURN_TIME_CODEC, false).build();
    public static final DataMapType<Item, FurnaceFuel> INCUBATOR_FUEL = DataMapType.builder(Identifier.fromNamespaceAndPath(Aether.MODID, "incubator_fuel"), Registries.ITEM, FurnaceFuel.CODEC).synced(FurnaceFuel.BURN_TIME_CODEC, false).build();
}
