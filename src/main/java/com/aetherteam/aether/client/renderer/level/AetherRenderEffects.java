// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/level/AetherRenderEffects.java）
package com.aetherteam.aether.client.renderer.level;

import com.aetherteam.aether.Aether;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;

public class AetherRenderEffects {
    public static final Identifier AETHER_SKYBOX_ID = Identifier.fromNamespaceAndPath(Aether.MODID, "the_aether");
    public static final CustomSkyboxRenderer AETHER_EFFECTS = new AetherSkyRenderEffects();

    public static void registerRenderEffects(RegisterCustomEnvironmentEffectRendererEvent event) {
        event.registerSkyboxRenderer(AETHER_SKYBOX_ID, AETHER_EFFECTS);
    }
}
