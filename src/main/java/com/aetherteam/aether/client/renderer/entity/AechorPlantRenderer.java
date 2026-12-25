// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/AechorPlantRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.AechorPlantModel;
import com.aetherteam.aether.client.renderer.entity.state.AechorPlantRenderState;
import com.aetherteam.aether.entity.monster.AechorPlant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class AechorPlantRenderer extends MobRenderer<AechorPlant, AechorPlantRenderState, AechorPlantModel> {
    private static final Identifier AECHOR_PLANT_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/aechor_plant/aechor_plant.png");

    public AechorPlantRenderer(EntityRendererProvider.Context context) {
        super(context, new AechorPlantModel(context.bakeLayer(AetherModelLayers.AECHOR_PLANT)), 0.3F);
    }

    @Override
    public AechorPlantRenderState createRenderState() {
        return new AechorPlantRenderState();
    }

    @Override
    public void extractRenderState(AechorPlant entity, AechorPlantRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.hurtTime = entity.hurtTime;
        state.targetingEntity = entity.getTargetingEntity();
        state.size = entity.getSize();
        state.ageInTicks = Mth.lerp(partialTicks, entity.getSinage(), entity.getSinage() + entity.getSinageAdd());
        state.shadowRadiusValue = Math.max(0.0F, (0.625F + state.size / 6.0F) - 0.25F);
    }

    @Override
    protected void scale(AechorPlantRenderState state, PoseStack poseStack) {
        float f2 = 0.625F + state.size / 6.0F;
        poseStack.scale(f2, f2, f2);
        poseStack.translate(0.0F, 1.2F, 0.0F);
    }

    @Override
    protected float getShadowRadius(AechorPlantRenderState state) {
        return state.shadowRadiusValue;
    }

    @Override
    public Identifier getTextureLocation(AechorPlantRenderState state) {
        return AECHOR_PLANT_TEXTURE;
    }
}
