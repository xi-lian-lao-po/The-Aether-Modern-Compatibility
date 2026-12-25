// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/CockatriceRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.CockatriceMarkingsLayer;
import com.aetherteam.aether.client.renderer.entity.model.BipedBirdModel;
import com.aetherteam.aether.client.renderer.entity.model.CockatriceModel;
import com.aetherteam.aether.client.renderer.entity.state.BipedBirdRenderState;
import com.aetherteam.aether.entity.monster.Cockatrice;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class CockatriceRenderer extends MobRenderer<Cockatrice, BipedBirdRenderState, CockatriceModel> {
    private static final Identifier COCKATRICE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/cockatrice/cockatrice.png");

    public CockatriceRenderer(EntityRendererProvider.Context context) {
        super(context, new CockatriceModel(context.bakeLayer(AetherModelLayers.COCKATRICE)), 0.7F);
        this.addLayer(new CockatriceMarkingsLayer<>(this));
    }

    @Override
    public BipedBirdRenderState createRenderState() {
        return new BipedBirdRenderState();
    }

    @Override
    public void extractRenderState(Cockatrice entity, BipedBirdRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isEntityOnGround = entity.isEntityOnGround();
        state.ageInTicks = BipedBirdModel.setupWingsAnimation(entity, partialTicks);
    }

    @Override
    protected void scale(BipedBirdRenderState state, PoseStack poseStack) {
        poseStack.scale(1.8F, 1.8F, 1.8F);
    }

    @Override
    public Identifier getTextureLocation(BipedBirdRenderState state) {
        return COCKATRICE_TEXTURE;
    }
}
