// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/SentryRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.SentryGlowLayer;
import com.aetherteam.aether.client.renderer.entity.state.SentryRenderState;
import com.aetherteam.aether.entity.monster.dungeon.Sentry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class SentryRenderer extends MobRenderer<Sentry, SentryRenderState, SlimeModel> {
    private static final Identifier SENTRY_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sentry/sentry.png");
    private static final Identifier SENTRY_LIT_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sentry/sentry_lit.png");

    public SentryRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(AetherModelLayers.SENTRY)), 0.3F);
        this.addLayer(new SentryGlowLayer(this));
    }

    @Override
    public SentryRenderState createRenderState() {
        return new SentryRenderState();
    }

    @Override
    public void extractRenderState(Sentry entity, SentryRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isAwake = entity.isAwake();
        state.size = entity.getSize();
    }

    @Override
    protected void scale(SentryRenderState state, PoseStack poseStack) {
        float f = 0.879F;
        poseStack.scale(f, f, f);
        float f1 = state.size + 1.0F;
        poseStack.scale(f1, f1, f1);
    }

    @Override
    public Identifier getTextureLocation(SentryRenderState state) {
        return state.isAwake ? SENTRY_LIT_TEXTURE : SENTRY_TEXTURE;
    }
}
