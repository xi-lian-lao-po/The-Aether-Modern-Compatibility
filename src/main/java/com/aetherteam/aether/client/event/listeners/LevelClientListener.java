// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/event/listeners/LevelClientListener.java）
package com.aetherteam.aether.client.event.listeners;

import com.aetherteam.aether.client.event.hooks.LevelClientHooks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public class LevelClientListener {

    public static void listen(IEventBus bus) {
        bus.addListener(LevelClientListener::onRenderLevelLast);
    }

    public static void onRenderLevelLast(RenderLevelStageEvent.AfterTranslucentParticles event) {
        PoseStack poseStack = event.getPoseStack();
        Minecraft minecraft = Minecraft.getInstance();
        Camera camera = minecraft.gameRenderer.getMainCamera();
        LevelClientHooks.renderDungeonBlockOverlays(poseStack, camera, minecraft);
    }
}
