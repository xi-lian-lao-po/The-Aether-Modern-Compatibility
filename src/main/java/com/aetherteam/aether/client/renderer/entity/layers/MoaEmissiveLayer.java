// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/MoaEmissiveLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.client.renderer.entity.model.MoaModel;
import com.aetherteam.aether.client.renderer.entity.state.MoaRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class MoaEmissiveLayer extends RenderLayer<MoaRenderState, MoaModel> {
    public MoaEmissiveLayer(RenderLayerParent<MoaRenderState, MoaModel> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, MoaRenderState state, float yRot, float xRot) {
        if (state.emissiveTexture != null && !state.isInvisible) {
            submitNodeCollector.order(1).submitModel(
                    this.getParentModel(), state, poseStack, RenderTypes.eyes(state.emissiveTexture), 15728640, OverlayTexture.NO_OVERLAY, state.outlineColor, null
            );
        }
    }
}
