// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/PhygRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.AetherSaddleLayer;
import com.aetherteam.aether.client.renderer.entity.layers.PhygHaloLayer;
import com.aetherteam.aether.client.renderer.entity.layers.QuadrupedWingsLayer;
import com.aetherteam.aether.client.renderer.entity.model.HaloModel;
import com.aetherteam.aether.client.renderer.entity.model.QuadrupedWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.PhygRenderState;
import com.aetherteam.aether.entity.passive.Phyg;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class PhygRenderer extends MobRenderer<Phyg, PhygRenderState, PigModel> {
    private static final Identifier PHYG_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/phyg/phyg.png");
    private static final Identifier PHYG_WINGS_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/phyg/phyg_wings.png");
    private static final Identifier SADDLE_TEXTURE = Identifier.withDefaultNamespace("textures/entity/pig/pig_saddle.png");

    public PhygRenderer(EntityRendererProvider.Context context) {
        super(context, new PigModel(context.bakeLayer(AetherModelLayers.PHYG)), 0.7F);
        this.addLayer(new QuadrupedWingsLayer<>(this, new QuadrupedWingsModel<>(context.bakeLayer(AetherModelLayers.PHYG_WINGS)), PHYG_WINGS_TEXTURE));
        this.addLayer(new AetherSaddleLayer<>(this, new PigModel(context.bakeLayer(AetherModelLayers.PHYG_SADDLE)), SADDLE_TEXTURE, state -> state.isSaddled));
        this.addLayer(new PhygHaloLayer(this, new HaloModel<>(context.bakeLayer(AetherModelLayers.PHYG_HALO))));
    }

    @Override
    public PhygRenderState createRenderState() {
        return new PhygRenderState();
    }

    @Override
    public void extractRenderState(Phyg entity, PhygRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isSaddled = entity.isSaddled();
        state.isKingPhygieBoo = entity.hasCustomName() && entity.getName().getString().equals("KingPhygieBoo");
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
    public Identifier getTextureLocation(PhygRenderState state) {
        return PHYG_TEXTURE;
    }
}
