// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/ring/ZaniteRingItem.java）
package com.aetherteam.aether.item.accessories.ring;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.item.accessories.abilities.ZaniteAccessory;

/**
 * 紫晶戒指：随耐久损耗提升挖掘速度。
 */
public class ZaniteRingItem extends RingItem implements ZaniteAccessory {
    public ZaniteRingItem(Properties properties) {
        super(AetherSoundEvents.ITEM_ACCESSORY_EQUIP_ZANITE_RING, properties.repairable(AetherTags.Items.ZANITE_REPAIRING));
    }
}
