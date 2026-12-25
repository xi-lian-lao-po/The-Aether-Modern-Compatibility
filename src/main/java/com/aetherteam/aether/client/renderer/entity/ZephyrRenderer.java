// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/ZephyrRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.ZephyrTransparencyLayer;
import com.aetherteam.aether.client.renderer.entity.model.ClassicZephyrModel;
import com.aetherteam.aether.client.renderer.entity.model.ZephyrModel;
import com.aetherteam.aether.client.renderer.entity.state.ZephyrRenderState;
import com.aetherteam.aether.entity.monster.Zephyr;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ZephyrRenderer extends MultiModelRenderer<Zephyr, ZephyrRenderState, EntityModel<ZephyrRenderState>, ZephyrModel, ClassicZephyrModel> {
    private static final Identifier ZEPHYR_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/zephyr/zephyr.png");
    private static final Identifier ZEPHYR_CLASSIC_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/zephyr/zephyr_classic.png");

    private final ZephyrModel defaultModel;
    private final ClassicZephyrModel oldModel;

    public ZephyrRenderer(EntityRendererProvider.Context context) {
        super(context, new ZephyrModel(context.bakeLayer(AetherModelLayers.ZEPHYR)), 0.5F);
        this.addLayer(new ZephyrTransparencyLayer(this, new ZephyrModel(context.getModelSet().bakeLayer(AetherModelLayers.ZEPHYR_TRANSPARENCY))));
        this.defaultModel = new ZephyrModel(context.bakeLayer(AetherModelLayers.ZEPHYR));
        this.oldModel = new ClassicZephyrModel(context.bakeLayer(AetherModelLayers.ZEPHYR_CLASSIC));
    }

    @Override
    public ZephyrRenderState createRenderState() {
        return new ZephyrRenderState();
    }

    @Override
    public void extractRenderState(Zephyr entity, ZephyrRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.cloudScale = Math.min(Mth.lerp(partialTicks, entity.getCloudScale(), entity.getCloudScale() + entity.getCloudScaleAdd()), 38.0F);
        state.ageInTicks = Mth.lerp(partialTicks, entity.getTailRot(), entity.getTailRot() + entity.getTailRotAdd());
        state.useClassicModel = AetherConfig.CLIENT.legacy_models.get();
    }

    @Override
    protected void scale(ZephyrRenderState state, PoseStack poseStack) {
        float f1 = state.cloudScale / 38.0F;
        if (f1 < 0.0F) {
            f1 = 0.0F;
        }
        f1 = 1.0F / ((float) Math.pow(f1, 5) * 2.0F + 1.0F);
        float f2 = (8.0F + f1) / 2.0F;
        float f3 = (8.0F + 1.0F / f1) / 2.0F;

        poseStack.scale(f3, f2, f3);
        poseStack.translate(0.0F, 0.5F, 0.0F);

        if (state.useClassicModel) {
            poseStack.scale(0.8F, 0.8F, 0.8F);
            poseStack.translate(0.0F, -0.1F, 0.0F);
        }
    }

    @Override
    public ZephyrModel getDefaultModel() {
        return this.defaultModel;
    }

    @Override
    public ClassicZephyrModel getOldModel() {
        return this.oldModel;
    }

    @Override
    public Identifier getDefaultTexture() {
        return ZEPHYR_TEXTURE;
    }

    @Override
    public Identifier getOldTexture() {
        return ZEPHYR_CLASSIC_TEXTURE;
    }
}
