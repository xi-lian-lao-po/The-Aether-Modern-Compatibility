// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/PhygHaloLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.model.HaloModel;
import com.aetherteam.aether.client.renderer.entity.state.PhygRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class PhygHaloLayer extends RenderLayer<PhygRenderState, PigModel> {
    private static final Identifier HALO_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/perks/halo.png");
    private final HaloModel<PhygRenderState> phygHalo;

    public PhygHaloLayer(RenderLayerParent<PhygRenderState, PigModel> entityRenderer, HaloModel<PhygRenderState> haloModel) {
        super(entityRenderer);
        this.phygHalo = haloModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, PhygRenderState state, float yRot, float xRot) {
        if (state.isKingPhygieBoo) {
            ModelPart head = this.getParentModel().root().getChild("head");
            this.phygHalo.halo.yRot = head.yRot;
            this.phygHalo.halo.xRot = head.xRot;
            submitNodeCollector.order(1).submitModelPart(
                    this.phygHalo.halo, poseStack, RenderTypes.eyes(HALO_LOCATION), lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, 1073741823, null, state.outlineColor
            );
        }
    }
}
