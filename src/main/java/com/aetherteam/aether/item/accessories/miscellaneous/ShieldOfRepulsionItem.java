// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/miscellaneous/ShieldOfRepulsionItem.java）
package com.aetherteam.aether.item.accessories.miscellaneous;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.inventory.AetherAccessorySlots;
import com.aetherteam.aether.item.accessories.AccessoryItem;
import com.aetherteam.aether.item.accessories.SlotIdentifierHolder;
import net.minecraft.resources.Identifier;

/**
 * 斥力盾饰品。
 */
public class ShieldOfRepulsionItem extends AccessoryItem implements SlotIdentifierHolder {
    private static final Identifier SHIELD_OF_REPULSION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/accessory/shield_of_repulsion/shield_of_repulsion_accessory.png");
    private static final Identifier SHIELD_OF_REPULSION_INACTIVE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/accessory/shield_of_repulsion/shield_of_repulsion_inactive_accessory.png");
    private static final Identifier SHIELD_OF_REPULSION_SLIM = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/accessory/shield_of_repulsion/shield_of_repulsion_slim_accessory.png");
    private static final Identifier SHIELD_OF_REPULSION_SLIM_INACTIVE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/accessory/shield_of_repulsion/shield_of_repulsion_slim_inactive_accessory.png");

    public ShieldOfRepulsionItem(Properties properties) {
        super(properties);
    }

    public Identifier getShieldOfRepulsionTexture() {
        return SHIELD_OF_REPULSION;
    }

    public Identifier getShieldOfRepulsionInactiveTexture() {
        return SHIELD_OF_REPULSION_INACTIVE;
    }

    public Identifier getShieldOfRepulsionSlimTexture() {
        return SHIELD_OF_REPULSION_SLIM;
    }

    public Identifier getShieldOfRepulsionSlimInactiveTexture() {
        return SHIELD_OF_REPULSION_SLIM_INACTIVE;
    }

    @Override
    public String getIdentifier() {
        return getStaticIdentifier();
    }

    public static String getStaticIdentifier() {
        return AetherAccessorySlots.getShieldSlotType();
    }
}
