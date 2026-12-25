// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/AerwhaleRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.AerwhaleModel;
import com.aetherteam.aether.client.renderer.entity.model.ClassicAerwhaleModel;
import com.aetherteam.aether.client.renderer.entity.state.AerwhaleRenderState;
import com.aetherteam.aether.entity.passive.Aerwhale;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class AerwhaleRenderer extends MultiModelRenderer<Aerwhale, AerwhaleRenderState, EntityModel<AerwhaleRenderState>, AerwhaleModel, ClassicAerwhaleModel> {
    private static final Identifier AERWHALE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/aerwhale/aerwhale.png");
    private static final Identifier AERWHALE_CLASSIC_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/aerwhale/aerwhale_classic.png");
    private final AerwhaleModel defaultModel;
    private final ClassicAerwhaleModel oldModel;

    public AerwhaleRenderer(EntityRendererProvider.Context context) {
        super(context, new AerwhaleModel(context.bakeLayer(AetherModelLayers.AERWHALE)), 0.5F);
        this.defaultModel = new AerwhaleModel(context.bakeLayer(AetherModelLayers.AERWHALE));
        this.oldModel = new ClassicAerwhaleModel(context.bakeLayer(AetherModelLayers.AERWHALE_CLASSIC));
    }

    @Override
    public AerwhaleRenderState createRenderState() {
        return new AerwhaleRenderState();
    }

    @Override
    public void extractRenderState(Aerwhale entity, AerwhaleRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.xRotData = Mth.lerp(partialTicks, entity.getXRotOData(), entity.getXRotData());
        state.useClassicModel = AetherConfig.CLIENT.legacy_models.get();
    }

    @Override
    protected void scale(AerwhaleRenderState state, PoseStack poseStack) {
        poseStack.translate(0.0F, -0.5F, 0.0F);
        poseStack.scale(2.0F, 2.0F, 2.0F);
    }

    @Override
    protected void setupRotations(AerwhaleRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        poseStack.mulPose(Axis.XP.rotationDegrees(state.xRotData));
    }

    @Override
    public AerwhaleModel getDefaultModel() {
        return this.defaultModel;
    }

    @Override
    public ClassicAerwhaleModel getOldModel() {
        return this.oldModel;
    }

    @Override
    public Identifier getDefaultTexture() {
        return AERWHALE_TEXTURE;
    }

    @Override
    public Identifier getOldTexture() {
        return AERWHALE_CLASSIC_TEXTURE;
    }
}
