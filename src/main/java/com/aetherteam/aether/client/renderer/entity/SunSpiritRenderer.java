// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/SunSpiritRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.SunSpiritModel;
import com.aetherteam.aether.client.renderer.entity.state.SunSpiritRenderState;
import com.aetherteam.aether.entity.monster.dungeon.boss.SunSpirit;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class SunSpiritRenderer extends MobRenderer<SunSpirit, SunSpiritRenderState, SunSpiritModel<SunSpiritRenderState>> {
    private static final Identifier SUN_SPIRIT_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sun_spirit/sun_spirit.png");
    private static final Identifier FROZEN_SPIRIT_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sun_spirit/frozen_sun_spirit.png");

    public SunSpiritRenderer(EntityRendererProvider.Context context) {
        super(context, new SunSpiritModel<>(context.bakeLayer(AetherModelLayers.SUN_SPIRIT)), 0.8F);
    }

    @Override
    public SunSpiritRenderState createRenderState() {
        return new SunSpiritRenderState();
    }

    @Override
    public void extractRenderState(SunSpirit entity, SunSpiritRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isFrozen = entity.isFrozen();
    }

    @Override
    protected void scale(SunSpiritRenderState state, PoseStack poseStack) {
        poseStack.scale(2.25F, 2.25F, 2.25F);
        poseStack.translate(0.0F, 0.85F, 0.0F);
    }

    @Override
    public Identifier getTextureLocation(SunSpiritRenderState state) {
        return state.isFrozen ? FROZEN_SPIRIT_TEXTURE : SUN_SPIRIT_TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(SunSpirit sunSpirit, BlockPos pos) {
        return 15;
    }

    @Override
    protected int getSkyLightLevel(SunSpirit sunSpirit, BlockPos pos) {
        return 15;
    }
}
