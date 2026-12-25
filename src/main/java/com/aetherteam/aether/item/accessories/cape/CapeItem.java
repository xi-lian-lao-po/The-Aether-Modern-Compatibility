// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/cape/CapeItem.java）
package com.aetherteam.aether.item.accessories.cape;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.inventory.AetherAccessorySlots;
import com.aetherteam.aether.item.accessories.AccessoryItem;
import com.aetherteam.aether.item.accessories.SlotIdentifierHolder;
import net.minecraft.resources.Identifier;

/**
 * 披风饰品基类。
 */
public class CapeItem extends AccessoryItem implements SlotIdentifierHolder {
    protected Identifier CAPE_LOCATION;

    public CapeItem(String capeLocation, Properties properties) {
        this(Identifier.fromNamespaceAndPath(Aether.MODID, capeLocation), properties);
    }

    public CapeItem(Identifier capeLocation, Properties properties) {
        super(AetherSoundEvents.ITEM_ACCESSORY_EQUIP_CAPE, properties);
        this.setRenderTexture(capeLocation.getNamespace(), capeLocation.getPath());
    }

    public void setRenderTexture(String modId, String registryName) {
        this.CAPE_LOCATION = Identifier.fromNamespaceAndPath(modId, "textures/models/accessory/capes/" + registryName + "_accessory.png");
    }

    public Identifier getCapeTexture() {
        return this.CAPE_LOCATION;
    }

    @Override
    public String getIdentifier() {
        return getStaticIdentifier();
    }

    public static String getStaticIdentifier() {
        return AetherAccessorySlots.getCapeSlotType();
    }
}
