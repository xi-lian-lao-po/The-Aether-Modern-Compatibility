// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/event/listeners/abilities/AccessoryAbilityClientListener.java）
package com.aetherteam.aether.client.event.listeners.abilities;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.client.AetherClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

public class AccessoryAbilityClientListener {

    public static void listen(IEventBus bus) {
        bus.addListener(AccessoryAbilityClientListener::onRenderPlayer);
        bus.addListener(AccessoryAbilityClientListener::onRenderHand);
    }

    public static void onRenderPlayer(RenderPlayerEvent.Pre<?> event) {
        if (!event.isCanceled() && Minecraft.getInstance().level != null) {
            if (Minecraft.getInstance().level.getEntity(event.getRenderState().id) instanceof Player player) {
                if (player.getData(AetherDataAttachments.AETHER_PLAYER).isWearingInvisibilityCloak()) {
                    event.setCanceled(true);
                }
            }
        }
    }

    public static void onRenderHand(RenderArmEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!event.isCanceled() && player != null) {
            if (player.getData(AetherDataAttachments.AETHER_PLAYER).isWearingInvisibilityCloak()) {
                event.setCanceled(true);
            }
        }
    }
}
