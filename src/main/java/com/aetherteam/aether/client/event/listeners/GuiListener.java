// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/event/listeners/GuiListener.java）
package com.aetherteam.aether.client.event.listeners;

import com.aetherteam.aether.client.AetherClient;
import com.aetherteam.aether.client.event.hooks.GuiHooks;
import com.aetherteam.aether.client.gui.component.inventory.AccessoryButton;
import com.aetherteam.aether.client.gui.screen.inventory.AetherAccessoriesScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Tuple;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.UUID;

public class GuiListener {

    public static void listen(IEventBus bus) {
        bus.addListener(GuiListener::onGuiInitialize);
        bus.addListener(GuiListener::onGuiDraw);
        bus.addListener(GuiListener::onClientTick);
        bus.addListener(GuiListener::onKeyPress);
        bus.addListener(GuiListener::onRenderBossBar);
    }

    public static void onGuiInitialize(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();

        Tuple<Integer, Integer> offsets = AetherAccessoriesScreen.getButtonOffset(screen);
        AccessoryButton inventoryAccessoryButton = GuiHooks.setupAccessoryButton(screen, offsets);
        if (inventoryAccessoryButton != null) {
            if (GuiHooks.isAccessoryButtonEnabled()) {
                event.addListener(inventoryAccessoryButton);
            }
        }

        GridLayout layout = GuiHooks.setupPerksButtons(screen);
        if (layout != null) {
            if (!GuiHooks.isAccessoryButtonEnabled()) {
                layout.visitWidgets(event::addListener);
            }
        }
    }

    public static void onGuiDraw(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        GuiGraphicsExtractor guiGraphics = event.getGuiGraphics();
        if (!ModList.get().isLoaded("tipsmod")) {
            GuiHooks.drawTrivia(screen, guiGraphics);
        }
        GuiHooks.drawAetherTravelMessage(screen, guiGraphics);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        GuiHooks.handlePatreonRefreshRebound();
    }

    public static void onKeyPress(InputEvent.Key event) {
        GuiHooks.openAccessoryMenu();
        GuiHooks.closeContainerMenu(event.getKey(), event.getAction());
    }

    public static void onRenderBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        GuiGraphicsExtractor guiGraphics = event.getGuiGraphics();
        LerpingBossEvent bossEvent = event.getBossEvent();
        UUID bossUUID = bossEvent.getId();
        if (GuiHooks.isAetherBossBar(bossUUID)) {
            GuiHooks.drawBossHealthBar(guiGraphics, event.getX(), event.getY(), bossEvent);
            event.setIncrement(event.getIncrement() + 13);
        }
    }
}
