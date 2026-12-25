// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/AetherArmorMaterials.java）
package com.aetherteam.aether.item.combat;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.google.common.collect.Maps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * 天境盔甲材质与装备资源键定义（26.1.2 标准）。
 */
public final class AetherArmorMaterials {
    public static final ResourceKey<EquipmentAsset> ZANITE_ASSET = createAsset("zanite");
    public static final ResourceKey<EquipmentAsset> GRAVITITE_ASSET = createAsset("gravitite");
    public static final ResourceKey<EquipmentAsset> NEPTUNE_ASSET = createAsset("neptune");
    public static final ResourceKey<EquipmentAsset> VALKYRIE_ASSET = createAsset("valkyrie");
    public static final ResourceKey<EquipmentAsset> PHOENIX_ASSET = createAsset("phoenix");
    public static final ResourceKey<EquipmentAsset> OBSIDIAN_ASSET = createAsset("obsidian");
    public static final ResourceKey<EquipmentAsset> SENTRY_ASSET = createAsset("sentry");

    public static final ArmorMaterial ZANITE = new ArmorMaterial(
        15,
        makeDefense(2, 5, 6, 2, 0),
        9,
        AetherSoundEvents.ITEM_ARMOR_EQUIP_ZANITE,
        0.0F,
        0.0F,
        AetherTags.Items.ZANITE_REPAIRING,
        ZANITE_ASSET
    );
    public static final ArmorMaterial GRAVITITE = new ArmorMaterial(
        33,
        makeDefense(3, 6, 8, 3, 0),
        10,
        AetherSoundEvents.ITEM_ARMOR_EQUIP_GRAVITITE,
        2.0F,
        0.0F,
        AetherTags.Items.GRAVITITE_REPAIRING,
        GRAVITITE_ASSET
    );
    public static final ArmorMaterial NEPTUNE = new ArmorMaterial(
        15,
        makeDefense(2, 5, 6, 2, 0),
        10,
        AetherSoundEvents.ITEM_ARMOR_EQUIP_NEPTUNE,
        1.0F,
        0.0F,
        AetherTags.Items.NEPTUNE_REPAIRING,
        NEPTUNE_ASSET
    );
    public static final ArmorMaterial VALKYRIE = new ArmorMaterial(
        33,
        makeDefense(3, 6, 8, 3, 0),
        10,
        AetherSoundEvents.ITEM_ARMOR_EQUIP_VALKYRIE,
        2.0F,
        0.0F,
        AetherTags.Items.VALKYRIE_REPAIRING,
        VALKYRIE_ASSET
    );
    public static final ArmorMaterial PHOENIX = new ArmorMaterial(
        33,
        makeDefense(3, 6, 8, 3, 0),
        10,
        AetherSoundEvents.ITEM_ARMOR_EQUIP_PHOENIX,
        2.0F,
        0.0F,
        AetherTags.Items.PHOENIX_REPAIRING,
        PHOENIX_ASSET
    );
    public static final ArmorMaterial OBSIDIAN = new ArmorMaterial(
        37,
        makeDefense(3, 6, 8, 3, 0),
        15,
        AetherSoundEvents.ITEM_ARMOR_EQUIP_OBSIDIAN,
        3.0F,
        0.0F,
        AetherTags.Items.OBSIDIAN_REPAIRING,
        OBSIDIAN_ASSET
    );
    public static final ArmorMaterial SENTRY = new ArmorMaterial(
        15,
        makeDefense(2, 5, 6, 2, 0),
        9,
        AetherSoundEvents.ITEM_ARMOR_EQUIP_SENTRY,
        0.0F,
        0.0F,
        AetherTags.Items.SENTRY_REPAIRING,
        SENTRY_ASSET
    );

    private static final Map<Identifier, ArmorMaterial> BY_ASSET = Map.of(
        ZANITE_ASSET.identifier(), ZANITE,
        GRAVITITE_ASSET.identifier(), GRAVITITE,
        NEPTUNE_ASSET.identifier(), NEPTUNE,
        VALKYRIE_ASSET.identifier(), VALKYRIE,
        PHOENIX_ASSET.identifier(), PHOENIX,
        OBSIDIAN_ASSET.identifier(), OBSIDIAN,
        SENTRY_ASSET.identifier(), SENTRY
    );

    private AetherArmorMaterials() {
    }

    private static ResourceKey<EquipmentAsset> createAsset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Aether.MODID, name));
    }

    private static Map<ArmorType, Integer> makeDefense(int boots, int legs, int chest, int helm, int body) {
        return Maps.newEnumMap(
            Map.of(
                ArmorType.BOOTS, boots,
                ArmorType.LEGGINGS, legs,
                ArmorType.CHESTPLATE, chest,
                ArmorType.HELMET, helm,
                ArmorType.BODY, body
            )
        );
    }

    /**
     * 按资产标识查找天境盔甲材质，供战利品修改器等模块匹配使用。
     */
    @Nullable
    public static ArmorMaterial forAsset(Identifier assetId) {
        return BY_ASSET.get(assetId);
    }

    /**
     * 按名称查找天境盔甲材质。
     */
    @Nullable
    public static ArmorMaterial byName(String name) {
        Identifier id = name.contains(":") ? Identifier.parse(name) : Identifier.fromNamespaceAndPath(Aether.MODID, name);
        return BY_ASSET.get(id);
    }
}
