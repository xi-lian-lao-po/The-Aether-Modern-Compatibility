// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/client/BossHealthOverlayMixin.java）
package com.aetherteam.aether.mixin.mixins.client;

import com.aetherteam.aether.client.event.hooks.GuiHooks;
import com.aetherteam.aether.entity.AetherBossMob;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin {

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
        at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;onCustomizeBossEventProgress(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lcom/mojang/blaze3d/platform/Window;Lnet/minecraft/client/gui/components/LerpingBossEvent;III)Lnet/neoforged/neoforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;")
    )
    private CustomizeGuiOverlayEvent.BossEventProgress aether$onCustomizeBossEventProgress(
        GuiGraphicsExtractor graphics, Window window, LerpingBossEvent bossInfo, int x, int y, int increment,
        Operation<CustomizeGuiOverlayEvent.BossEventProgress> original
    ) {
        CustomizeGuiOverlayEvent.BossEventProgress event = original.call(graphics, window, bossInfo, x, y, increment);
        if (Minecraft.getInstance().level != null
            && GuiHooks.BOSS_EVENTS.containsKey(event.getBossEvent().getId())
            && Minecraft.getInstance().level.getEntity(GuiHooks.BOSS_EVENTS.get(event.getBossEvent().getId())) instanceof AetherBossMob<?>) {
            event.setCanceled(true);
        }
        return event;
    }
}
