// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/BlockLootAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.data.loot.BlockLootSubProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockLootSubProvider.class)
public interface BlockLootAccessor {
    @Accessor("NORMAL_LEAVES_SAPLING_CHANCES")
    static float[] aether$getNormalLeavesSaplingChances() {
        throw new AssertionError();
    }
}
