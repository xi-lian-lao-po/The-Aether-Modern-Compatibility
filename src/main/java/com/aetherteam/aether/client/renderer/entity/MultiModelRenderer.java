// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/MultiModelRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.AetherConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public abstract class MultiModelRenderer<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>, N extends M, O extends M> extends MobRenderer<T, S, M> {
    public MultiModelRenderer(EntityRendererProvider.Context context, N defaultModel, float shadowRadius) {
        super(context, defaultModel, shadowRadius);
    }

    @Override
    public void submit(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        this.model = this.getModel();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    @Override
    public M getModel() {
        return AetherConfig.CLIENT.legacy_models.get() ? this.getOldModel() : this.getDefaultModel();
    }

    public abstract N getDefaultModel();

    public abstract O getOldModel();

    @Override
    public Identifier getTextureLocation(S state) {
        return AetherConfig.CLIENT.legacy_models.get() ? this.getOldTexture() : this.getDefaultTexture();
    }

    public abstract Identifier getDefaultTexture();

    public abstract Identifier getOldTexture();
}
