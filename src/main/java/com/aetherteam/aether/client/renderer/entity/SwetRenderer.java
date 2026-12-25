// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/SwetRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.SwetOuterLayer;
import com.aetherteam.aether.client.renderer.entity.state.SwetRenderState;
import com.aetherteam.aether.entity.monster.Swet;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public abstract class SwetRenderer extends MobRenderer<Swet, SwetRenderState, SlimeModel> {
    public SwetRenderer(EntityRendererProvider.Context context, Identifier texture) {
        super(context, new SlimeModel(context.bakeLayer(AetherModelLayers.SWET)), 0.3F);
        this.addLayer(new SwetOuterLayer(this, new SlimeModel(context.bakeLayer(AetherModelLayers.SWET_OUTER)), texture));
    }

    @Override
    public SwetRenderState createRenderState() {
        return new SwetRenderState();
    }

    @Override
    public void extractRenderState(Swet entity, SwetRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.scale = entity.getWaterScale();
        state.swetHeight = Mth.lerp(partialTicks, entity.getSwetHeightO(), entity.getSwetHeight());
        state.swetWidth = Mth.lerp(partialTicks, entity.getSwetWidthO(), entity.getSwetWidth());
        if (!entity.getPassengers().isEmpty()) {
            state.passengerScaleBonus = (entity.getPassengers().getFirst().getBbWidth() + entity.getPassengers().getFirst().getBbHeight()) * 0.75F;
        } else {
            state.passengerScaleBonus = 0.0F;
        }
    }

    @Override
    protected void scale(SwetRenderState state, PoseStack poseStack) {
        float scale = 1.5F + state.passengerScaleBonus;
        poseStack.scale(state.swetWidth * scale, state.swetHeight * scale, state.swetWidth * scale);
        poseStack.scale(state.scale, state.scale, state.scale);
    }

    @Override
    protected float getShadowRadius(SwetRenderState state) {
        return 0.3F * state.swetWidth;
    }
}
