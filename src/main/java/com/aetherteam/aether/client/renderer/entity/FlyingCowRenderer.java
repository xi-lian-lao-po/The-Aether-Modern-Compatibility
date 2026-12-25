// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/FlyingCowRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.AetherSaddleLayer;
import com.aetherteam.aether.client.renderer.entity.layers.QuadrupedWingsLayer;
import com.aetherteam.aether.client.renderer.entity.model.QuadrupedWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.FlyingCowRenderState;
import com.aetherteam.aether.entity.passive.FlyingCow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class FlyingCowRenderer extends MobRenderer<FlyingCow, FlyingCowRenderState, CowModel> {
    private static final Identifier FLYING_COW_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/flying_cow/flying_cow.png");
    private static final Identifier FLYING_COW_WINGS_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/flying_cow/flying_cow_wings.png");
    private static final Identifier SADDLE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/flying_cow/flying_cow_saddle.png");

    public FlyingCowRenderer(EntityRendererProvider.Context context) {
        super(context, new CowModel(context.bakeLayer(AetherModelLayers.FLYING_COW)), 0.7F);
        this.addLayer(new QuadrupedWingsLayer<>(this, new QuadrupedWingsModel<>(context.bakeLayer(AetherModelLayers.FLYING_COW_WINGS)), FLYING_COW_WINGS_TEXTURE));
        this.addLayer(new AetherSaddleLayer<>(this, new CowModel(context.bakeLayer(AetherModelLayers.FLYING_COW_SADDLE)), SADDLE_TEXTURE, state -> state.isSaddled));
    }

    @Override
    public FlyingCowRenderState createRenderState() {
        return new FlyingCowRenderState();
    }

    @Override
    public void extractRenderState(FlyingCow entity, FlyingCowRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isSaddled = entity.isSaddled();
        state.isEntityOnGround = entity.isEntityOnGround();
        if (!Minecraft.getInstance().isPaused()) {
            float aimingForFold = state.isEntityOnGround ? 0.1F : 1.0F;
            entity.setWingAngle(entity.getWingFold() * Mth.sin(state.ageInTicks / 15.9F));
            entity.setWingFold(entity.getWingFold() + ((aimingForFold - entity.getWingFold()) / 37.5F));
        }
        state.wingAngle = entity.getWingAngle();
        state.wingFold = entity.getWingFold();
    }

    @Override
    public Identifier getTextureLocation(FlyingCowRenderState state) {
        return FLYING_COW_TEXTURE;
    }
}
