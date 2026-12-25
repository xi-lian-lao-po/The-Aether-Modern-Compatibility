// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/HammerProjectileRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.state.HammerProjectileRenderState;
import com.aetherteam.aether.entity.projectile.weapon.HammerProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class HammerProjectileRenderer extends EntityRenderer<HammerProjectile, HammerProjectileRenderState> {
    public static final Identifier KINGBDOGZ_WAVE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/projectile/kingbdogz_wave.png");
    public static final Identifier JEB_WAVE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/projectile/jeb_wave.png");

    public HammerProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public HammerProjectileRenderState createRenderState() {
        return new HammerProjectileRenderState();
    }

    @Override
    public void extractRenderState(HammerProjectile entity, HammerProjectileRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isJeb = entity.getIsJeb();
    }

    @Override
    public void submit(HammerProjectileRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(camera.orientation);
        Identifier texture = !state.isJeb ? KINGBDOGZ_WAVE_TEXTURE : JEB_WAVE_TEXTURE;
        int light = state.lightCoords;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(texture), (pose, consumer) -> {
            vertex(consumer, pose, light, 0.0F, 0.0F, 0.0F, 1.0F);
            vertex(consumer, pose, light, 1.0F, 0.0F, 1.0F, 1.0F);
            vertex(consumer, pose, light, 1.0F, 1.0F, 1.0F, 0.0F);
            vertex(consumer, pose, light, 0.0F, 1.0F, 0.0F, 0.0F);
        });
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, int packedLight, float offsetX, float offsetY, float textureX, float textureY) {
        consumer.addVertex(pose, offsetX - 0.5F, offsetY - 0.25F, 0.0F)
                .setColor(-1)
                .setUv(textureX, textureY)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
