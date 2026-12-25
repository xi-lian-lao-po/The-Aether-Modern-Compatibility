// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/LightningKnifeRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.client.renderer.entity.state.LightningKnifeRenderState;
import com.aetherteam.aether.entity.projectile.weapon.ThrownLightningKnife;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;

public class LightningKnifeRenderer extends EntityRenderer<ThrownLightningKnife, LightningKnifeRenderState> {
    private final ItemModelResolver itemModelResolver;

    public LightningKnifeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
        this.shadowRadius = 0.0F;
    }

    @Override
    public LightningKnifeRenderState createRenderState() {
        return new LightningKnifeRenderState();
    }

    @Override
    public void extractRenderState(ThrownLightningKnife entity, LightningKnifeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.yRot = entity.getYRot();
        state.xRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        this.itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.GUI, entity);
    }

    @Override
    public void submit(LightningKnifeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        Quaternionf quaternion = Axis.YP.rotationDegrees(state.yRot);
        quaternion.mul(Axis.XP.rotationDegrees(-state.xRot - 90.0F));
        quaternion.mul(Axis.ZP.rotationDegrees(-135.0F));
        poseStack.mulPose(quaternion);
        state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
