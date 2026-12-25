// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/SentryGlowLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.state.SentryRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class SentryGlowLayer extends RenderLayer<SentryRenderState, SlimeModel> {
    private static final RenderType SENTRY_EYE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sentry/eye.png"));

    public SentryGlowLayer(RenderLayerParent<SentryRenderState, SlimeModel> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, SentryRenderState state, float yRot, float xRot) {
        if (state.isAwake) {
            submitNodeCollector.order(1).submitModel(
                    this.getParentModel(), state, poseStack, this.renderType(), 15728640, OverlayTexture.NO_OVERLAY, state.outlineColor, null
            );
        }
    }

    public RenderType renderType() {
        return SENTRY_EYE;
    }
}
