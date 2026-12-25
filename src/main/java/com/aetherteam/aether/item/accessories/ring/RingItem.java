// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/ring/RingItem.java）
package com.aetherteam.aether.item.accessories.ring;

import com.aetherteam.aether.item.accessories.AccessoryItem;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

public class RingItem extends AccessoryItem {
    public RingItem(Holder<SoundEvent> ringSound, Properties properties) {
        super(ringSound, properties);
    }
}
