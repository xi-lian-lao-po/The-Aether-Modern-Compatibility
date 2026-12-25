// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/client/accessor/HeartTypeAccessor.java）
package com.aetherteam.aether.mixin.mixins.client.accessor;

import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Gui.HeartType.class)
public interface HeartTypeAccessor {
    @Invoker
    static Gui.HeartType callForPlayer(Player player) {
        throw new AssertionError();
    }
}
