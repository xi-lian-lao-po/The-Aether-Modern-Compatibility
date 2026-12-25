// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/QuadrupedWingsLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.client.renderer.entity.model.QuadrupedWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.WingedAnimalRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class QuadrupedWingsLayer<S extends WingedAnimalRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private final Identifier resourceLocation;
    private final QuadrupedWingsModel<S> wings;

    public QuadrupedWingsLayer(RenderLayerParent<S, M> entityRenderer, QuadrupedWingsModel<S> wingsModel, Identifier resourceLocation) {
        super(entityRenderer);
        this.wings = wingsModel;
        this.resourceLocation = resourceLocation;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        if (!state.isInvisible) {
            poseStack.pushPose();
            if (state.isBaby) {
                poseStack.scale(0.5F, 0.5F, 0.5F);
                poseStack.translate(0.0F, 1.5F, 0.0F);
            }
            submitNodeCollector.order(1).submitModel(
                    this.wings, state, poseStack, RenderTypes.entityCutout(this.resourceLocation), lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1, null, state.outlineColor, null
            );
            poseStack.popPose();
        }
    }
}
