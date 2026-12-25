// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/BlueSwetRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.state.SwetRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class BlueSwetRenderer extends SwetRenderer {
    private static final Identifier BLUE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/swet/swet_blue.png");

    public BlueSwetRenderer(EntityRendererProvider.Context context) {
        super(context, BLUE_TEXTURE);
    }

    @Override
    public Identifier getTextureLocation(SwetRenderState state) {
        return BLUE_TEXTURE;
    }
}
