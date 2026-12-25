// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/SliderRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.SliderGlowLayer;
import com.aetherteam.aether.client.renderer.entity.model.SliderModel;
import com.aetherteam.aether.client.renderer.entity.state.SliderRenderState;
import com.aetherteam.aether.entity.monster.dungeon.boss.Slider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public class SliderRenderer extends MobRenderer<Slider, SliderRenderState, SliderModel> {
    private static final Identifier SLIDER_ASLEEP_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/slider/slider_asleep.png");
    private static final Identifier SLIDER_ASLEEP_CRITICAL_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/slider/slider_asleep_critical.png");
    private static final Identifier SLIDER_AWAKE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/slider/slider_awake.png");
    private static final Identifier SLIDER_AWAKE_CRITICAL_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/slider/slider_awake_critical.png");

    public SliderRenderer(EntityRendererProvider.Context context) {
        super(context, new SliderModel(context.bakeLayer(AetherModelLayers.SLIDER)), 0.7F);
        this.addLayer(new SliderGlowLayer(this));
    }

    @Override
    public SliderRenderState createRenderState() {
        return new SliderRenderState();
    }

    @Override
    public void extractRenderState(Slider entity, SliderRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isAwake = entity.isAwake();
        state.isCritical = entity.isCritical();
        state.isDeadOrDying = entity.isDeadOrDying();
        state.hurtAngle = entity.getHurtAngle();
        state.hurtAngleX = entity.getHurtAngleX();
        state.hurtAngleZ = entity.getHurtAngleZ();
        state.bbHeight = entity.getBbHeight();
        if (!Minecraft.getInstance().isPaused() && entity.getHurtAngle() > 0.0F) {
            entity.setHurtAngle(Mth.lerp(partialTicks, entity.getHurtAngle(), entity.getHurtAngle() * 0.78F));
        }
    }

    @Override
    public void submit(SliderRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.isDeadOrDying) {
            super.submit(state, poseStack, submitNodeCollector, camera);
        }
    }

    @Override
    protected void setupRotations(SliderRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
        if (state.hurtAngle != 0.0F) {
            poseStack.mulPose(Axis.of(new Vector3f(state.hurtAngleX, 0.0F, -state.hurtAngleZ)).rotationDegrees(state.hurtAngle * -15.0F));
        }
        if (state.isUpsideDown) {
            poseStack.translate(0.0F, state.bbHeight + 0.1F, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    @Override
    public Identifier getTextureLocation(SliderRenderState state) {
        if (!state.isAwake) {
            return !state.isCritical ? SLIDER_ASLEEP_TEXTURE : SLIDER_ASLEEP_CRITICAL_TEXTURE;
        } else {
            return !state.isCritical ? SLIDER_AWAKE_TEXTURE : SLIDER_AWAKE_CRITICAL_TEXTURE;
        }
    }
}
