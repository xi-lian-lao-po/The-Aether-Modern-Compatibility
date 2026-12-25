// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/AbstractCrystalRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.client.renderer.entity.model.CrystalModel;
import com.aetherteam.aether.client.renderer.entity.state.CrystalRenderState;
import com.aetherteam.aether.entity.projectile.crystal.AbstractCrystal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public abstract class AbstractCrystalRenderer<T extends AbstractCrystal> extends EntityRenderer<T, CrystalRenderState> {
    private final CrystalModel crystal;

    public AbstractCrystalRenderer(EntityRendererProvider.Context context, CrystalModel crystalModel) {
        super(context);
        this.crystal = crystalModel;
    }

    @Override
    public CrystalRenderState createRenderState() {
        return new CrystalRenderState();
    }

    @Override
    public void extractRenderState(T entity, CrystalRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.spinAngle = ((float) entity.tickCount + partialTicks) * 0.1F * 360.0F;
    }

    @Override
    public void submit(CrystalRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.4F, 0.0F);
        RenderType renderType = RenderTypes.entityTranslucent(this.getTextureLocation(state));
        float angle = state.spinAngle;
        poseStack.mulPose(Axis.XP.rotationDegrees(angle));
        submitNodeCollector.submitModelPart(this.crystal.crystal1, poseStack, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        submitNodeCollector.submitModelPart(this.crystal.crystal2, poseStack, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor);
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        submitNodeCollector.submitModelPart(this.crystal.crystal3, poseStack, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    public abstract Identifier getTextureLocation(CrystalRenderState state);
}
