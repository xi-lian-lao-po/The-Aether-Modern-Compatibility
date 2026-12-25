// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/AetherAtlases.java）
package com.aetherteam.aether.client;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.block.AetherWoodTypes;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public class AetherAtlases {
    public static Material TREASURE_CHEST_MATERIAL;
    public static Material TREASURE_CHEST_LEFT_MATERIAL;
    public static Material TREASURE_CHEST_RIGHT_MATERIAL;

    public static void registerTreasureChestAtlases() {
        TREASURE_CHEST_MATERIAL = getChestMaterial("treasure_chest");
        TREASURE_CHEST_LEFT_MATERIAL = getChestMaterial("treasure_chest_left");
        TREASURE_CHEST_RIGHT_MATERIAL = getChestMaterial("treasure_chest_right");
    }

    public static void registerWoodTypeAtlases() {
        Sheets.addWoodType(AetherWoodTypes.SKYROOT);
    }

    public static Material getChestMaterial(String chestName) {
        return new Material(Identifier.fromNamespaceAndPath(Aether.MODID, "entity/tiles/chest/" + chestName));
    }
}
