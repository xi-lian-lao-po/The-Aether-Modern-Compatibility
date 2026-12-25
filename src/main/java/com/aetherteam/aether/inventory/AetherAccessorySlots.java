// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：inventory/AetherAccessorySlots.java）
package com.aetherteam.aether.inventory;

import com.aetherteam.aether.Aether;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * 天境饰品 Curios 槽位标识常量（与 data/aether/curios/slots/*.json 严格对应）。
 */
public final class AetherAccessorySlots {
    public static final String GLOVES_SLOT_ID = "aether_gloves";
    public static final String RING_SLOT_ID = "aether_ring";
    public static final String PENDANT_SLOT_ID = "aether_pendant";
    public static final String CAPE_SLOT_ID = "aether_cape";
    public static final String SHIELD_SLOT_ID = "aether_shield";
    public static final String ACCESSORY_SLOT_ID = "aether_accessory";

    public static final Identifier GLOVES_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, GLOVES_SLOT_ID);
    public static final Identifier RING_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, RING_SLOT_ID);
    public static final Identifier PENDANT_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, PENDANT_SLOT_ID);
    public static final Identifier CAPE_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, CAPE_SLOT_ID);
    public static final Identifier SHIELD_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, SHIELD_SLOT_ID);
    public static final Identifier ACCESSORY_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, ACCESSORY_SLOT_ID);

    /**
     * 天境经典饰品界面 6 类槽位顺序。
     */
    public static final List<String> ALL_AETHER_SLOTS = List.of(
        PENDANT_SLOT_ID,
        CAPE_SLOT_ID,
        SHIELD_SLOT_ID,
        RING_SLOT_ID,
        GLOVES_SLOT_ID,
        ACCESSORY_SLOT_ID
    );

    private AetherAccessorySlots() {
    }

    public static String getGlovesSlotType() {
        return GLOVES_SLOT_ID;
    }

    public static String getRingSlotType() {
        return RING_SLOT_ID;
    }

    public static String getPendantSlotType() {
        return PENDANT_SLOT_ID;
    }

    public static String getCapeSlotType() {
        return CAPE_SLOT_ID;
    }

    public static String getShieldSlotType() {
        return SHIELD_SLOT_ID;
    }

    public static String getAccessorySlotType() {
        return ACCESSORY_SLOT_ID;
    }
}
