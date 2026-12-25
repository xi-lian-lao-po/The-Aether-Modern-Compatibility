// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/AerbunnyRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.AerbunnyModel;
import com.aetherteam.aether.client.renderer.entity.state.AerbunnyRenderState;
import com.aetherteam.aether.entity.passive.Aerbunny;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class AerbunnyRenderer extends MobRenderer<Aerbunny, AerbunnyRenderState, AerbunnyModel> {
    private static final Identifier AERBUNNY_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/aerbunny/aerbunny.png");

    public AerbunnyRenderer(EntityRendererProvider.Context context) {
        super(context, new AerbunnyModel(context.bakeLayer(AetherModelLayers.AERBUNNY)), 0.3F);
    }

    @Override
    public AerbunnyRenderState createRenderState() {
        return new AerbunnyRenderState();
    }

    @Override
    public void extractRenderState(Aerbunny entity, AerbunnyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.puffiness = Mth.lerp(partialTicks, entity.getPuffiness(), entity.getPuffiness() - entity.getPuffSubtract()) / 20.0F;
        state.onGround = entity.onGround();
        state.deltaMovementY = entity.getDeltaMovement().y();
    }

    @Override
    protected void scale(AerbunnyRenderState state, PoseStack poseStack) {
        if (state.isBaby) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }
        poseStack.translate(0.0F, 0.2F, 0.0F);
    }

    @Override
    protected void setupRotations(AerbunnyRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        if (!state.onGround) {
            if (state.deltaMovementY > 0.5) {
                poseStack.mulPose(Axis.XN.rotationDegrees(Mth.rotLerp(state.partialTick, 0.0F, 15.0F)));
            } else if (state.deltaMovementY < -0.5) {
                poseStack.mulPose(Axis.XN.rotationDegrees(Mth.rotLerp(state.partialTick, 0.0F, -15.0F)));
            } else {
                poseStack.mulPose(Axis.XN.rotationDegrees((float) (state.deltaMovementY * 30.0)));
            }
        }
    }

    @Override
    public Identifier getTextureLocation(AerbunnyRenderState state) {
        return AERBUNNY_TEXTURE;
    }
}
