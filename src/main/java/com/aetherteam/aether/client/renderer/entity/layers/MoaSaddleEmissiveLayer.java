// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/MoaSaddleEmissiveLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.client.renderer.entity.model.MoaModel;
import com.aetherteam.aether.client.renderer.entity.state.MoaRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class MoaSaddleEmissiveLayer extends RenderLayer<MoaRenderState, MoaModel> {
    private final MoaModel saddle;

    public MoaSaddleEmissiveLayer(RenderLayerParent<MoaRenderState, MoaModel> entityRenderer, MoaModel saddleModel) {
        super(entityRenderer);
        this.saddle = saddleModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, MoaRenderState state, float yRot, float xRot) {
        if (state.isSaddled && !state.isInvisible && state.saddleEmissiveTexture != null) {
            submitNodeCollector.order(1).submitModel(
                    this.saddle, state, poseStack, RenderTypes.eyes(state.saddleEmissiveTexture), 15728640, OverlayTexture.NO_OVERLAY, state.outlineColor, null
            );
        }
    }
}
