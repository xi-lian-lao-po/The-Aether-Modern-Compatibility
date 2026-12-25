// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/CockatriceMarkingsLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.model.BipedBirdModel;
import com.aetherteam.aether.client.renderer.entity.state.BipedBirdRenderState;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class CockatriceMarkingsLayer<S extends BipedBirdRenderState, M extends BipedBirdModel<S>> extends EyesLayer<S, M> {
    private static final RenderType COCKATRICE_MARKINGS = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/cockatrice/cockatrice_emissive.png"));

    public CockatriceMarkingsLayer(RenderLayerParent<S, M> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public RenderType renderType() {
        return COCKATRICE_MARKINGS;
    }
}
