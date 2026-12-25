// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/ValkyrieWingsLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.client.renderer.entity.model.ValkyrieModel;
import com.aetherteam.aether.client.renderer.entity.model.ValkyrieWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.ValkyrieRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ValkyrieWingsLayer extends RenderLayer<ValkyrieRenderState, ValkyrieModel> {
    private final Identifier wingsLocation;
    private final ValkyrieWingsModel<ValkyrieRenderState> wings;

    public ValkyrieWingsLayer(RenderLayerParent<ValkyrieRenderState, ValkyrieModel> entityRenderer, Identifier wingsLocation, ValkyrieWingsModel<ValkyrieRenderState> wingsModel) {
        super(entityRenderer);
        this.wingsLocation = wingsLocation;
        this.wings = wingsModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, ValkyrieRenderState state, float yRot, float xRot) {
        if (!state.isInvisible) {
            this.setupWingRotation(state, state.ageInTicks);
            int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
            submitNodeCollector.order(1).submitModel(
                    this.wings, state, poseStack, RenderTypes.entityCutout(this.wingsLocation), lightCoords, overlayCoords, -1, null, state.outlineColor, null
            );
        }
    }

    public void setupWingRotation(ValkyrieRenderState state, float ticks) {
        float sinage = state.isEntityOnGround ? ticks * 0.15F : ticks * 0.75F;
        float targetYRot = Mth.sin(sinage) / 6.0F - 0.2F;
        float targetZRot = Mth.cos(sinage) / (state.isEntityOnGround ? 8.0F : 3.0F) - 0.125F;
        this.wings.leftWing.yRot = targetYRot;
        this.wings.leftWing.zRot = targetZRot;
        this.wings.rightWing.yRot = -targetYRot;
        this.wings.rightWing.zRot = -targetZRot;
    }
}
