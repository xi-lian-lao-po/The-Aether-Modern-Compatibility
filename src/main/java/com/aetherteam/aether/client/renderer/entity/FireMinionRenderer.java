// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/FireMinionRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.FireMinionModel;
import com.aetherteam.aether.client.renderer.entity.state.SunSpiritRenderState;
import com.aetherteam.aether.entity.monster.dungeon.FireMinion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class FireMinionRenderer extends MobRenderer<FireMinion, SunSpiritRenderState, FireMinionModel> {
    private static final Identifier SUN_SPIRIT_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sun_spirit/sun_spirit.png");
    private static final Identifier FROZEN_SPIRIT_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sun_spirit/frozen_sun_spirit.png");

    public FireMinionRenderer(EntityRendererProvider.Context context) {
        super(context, new FireMinionModel(context.bakeLayer(AetherModelLayers.FIRE_MINION)), 0.8F);
    }

    @Override
    public SunSpiritRenderState createRenderState() {
        return new SunSpiritRenderState();
    }

    @Override
    public void extractRenderState(FireMinion entity, SunSpiritRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        if (entity.hasCustomName()) {
            String name = entity.getName().getString();
            state.isFrozen = name.equals("JorgeQ") || name.equals("Jorge_SunSpirit");
        } else {
            state.isFrozen = false;
        }
    }

    @Override
    protected void scale(SunSpiritRenderState state, PoseStack poseStack) {
        poseStack.translate(0.0F, 0.35F, 0.0F);
    }

    @Override
    public Identifier getTextureLocation(SunSpiritRenderState state) {
        return state.isFrozen ? FROZEN_SPIRIT_TEXTURE : SUN_SPIRIT_TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(FireMinion fireMinion, BlockPos pos) {
        return 15;
    }

    @Override
    protected int getSkyLightLevel(FireMinion fireMinion, BlockPos pos) {
        return 15;
    }
}
