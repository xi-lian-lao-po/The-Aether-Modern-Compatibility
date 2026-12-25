// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/GoldenSwetRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.state.SwetRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GoldenSwetRenderer extends SwetRenderer {
    private static final Identifier GOLDEN_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/swet/swet_golden.png");

    public GoldenSwetRenderer(EntityRendererProvider.Context context) {
        super(context, GOLDEN_TEXTURE);
    }

    @Override
    public Identifier getTextureLocation(SwetRenderState state) {
        return GOLDEN_TEXTURE;
    }
}
