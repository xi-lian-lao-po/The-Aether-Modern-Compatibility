// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：event/listeners/capability/AetherPlayerListener.java）
package com.aetherteam.aether.event.listeners.capability;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.attachment.AetherPlayerAttachment;
import com.aetherteam.aether.event.hooks.CapabilityHooks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public class AetherPlayerListener {

    public static void listen(IEventBus bus) {
        bus.addListener(AetherPlayerListener::onPlayerLogin);
        bus.addListener(AetherPlayerListener::onPlayerLogout);
        bus.addListener(AetherPlayerListener::onPlayerJoinLevel);
        bus.addListener(AetherPlayerListener::onPlayerUpdate);
        bus.addListener(EventPriority.LOWEST, AetherPlayerListener::onPlayerClone);
        bus.addListener(AetherPlayerListener::onPlayerChangeDimension);
    }

    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        CapabilityHooks.AetherPlayerHooks.login(player);
    }

    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        CapabilityHooks.AetherPlayerHooks.logout(player);
    }

    public static void onPlayerJoinLevel(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        CapabilityHooks.AetherPlayerHooks.joinLevel(entity);
    }

    public static void onPlayerUpdate(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity livingEntity) {
            CapabilityHooks.AetherPlayerHooks.update(livingEntity);
        }
    }

    public static void onPlayerClone(PlayerEvent.Clone event) {
        CapabilityHooks.AetherPlayerHooks.clone(event.getEntity(), event.isWasDeath());
    }

    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        CapabilityHooks.AetherPlayerHooks.changeDimension(player);
    }
}
