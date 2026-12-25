// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/event/listeners/capability/AetherPlayerClientListener.java）
package com.aetherteam.aether.client.event.listeners.capability;

import com.aetherteam.aether.client.AetherClient;
import com.aetherteam.aether.client.event.hooks.CapabilityClientHooks;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

public class AetherPlayerClientListener {

    public static void listen(IEventBus bus) {
        bus.addListener(AetherPlayerClientListener::onMove);
        bus.addListener(AetherPlayerClientListener::onClick);
        bus.addListener(AetherPlayerClientListener::onPress);
    }

    public static void onMove(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        ClientInput input = event.getInput();
        CapabilityClientHooks.AetherPlayerHooks.movementInput(player, input);
    }

    public static void onClick(InputEvent.MouseButton.Post event) {
        int button = event.getButton();
        CapabilityClientHooks.AetherPlayerHooks.mouseInput(button);
    }

    public static void onPress(InputEvent.Key event) {
        int key = event.getKey();
        CapabilityClientHooks.AetherPlayerHooks.keyInput(key);
    }
}
