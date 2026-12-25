// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/SwetOuterLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.client.renderer.entity.state.SwetRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class SwetOuterLayer extends RenderLayer<SwetRenderState, SlimeModel> {
    private final SlimeModel outer;
    private final Identifier texture;

    public SwetOuterLayer(RenderLayerParent<SwetRenderState, SlimeModel> entityRenderer, SlimeModel outerModel, Identifier texture) {
        super(entityRenderer);
        this.outer = outerModel;
        this.texture = texture;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, SwetRenderState state, float yRot, float xRot) {
        boolean glowingWhileInvisible = state.appearsGlowing() && state.isInvisible;
        if (!state.isInvisible || glowingWhileInvisible) {
            int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
            if (glowingWhileInvisible) {
                submitNodeCollector.order(1).submitModel(
                        this.outer, state, poseStack, RenderTypes.outline(this.texture), lightCoords, overlayCoords, state.outlineColor, null
                );
            } else {
                submitNodeCollector.order(1).submitModel(
                        this.outer, state, poseStack, RenderTypes.entityTranslucent(this.texture), lightCoords, overlayCoords, state.outlineColor, null
                );
            }
        }
    }
}
