// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/accessory/layer/ArmorStandCapeLayer.java）
package com.aetherteam.aether.client.renderer.accessory.layer;

import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.accessory.model.CapeModel;
import com.aetherteam.aether.client.renderer.entity.state.AetherRenderStateData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class ArmorStandCapeLayer extends RenderLayer<ArmorStandRenderState, ArmorStandArmorModel> {
    private final CapeModel cape;

    public ArmorStandCapeLayer(RenderLayerParent<ArmorStandRenderState, ArmorStandArmorModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.cape = new CapeModel(modelSet.bakeLayer(AetherModelLayers.CAPE));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, ArmorStandRenderState state, float yRot, float xRot) {
        AetherRenderStateData.ArmorStandCapeData data = state.getRenderData(AetherRenderStateData.ARMOR_STAND_CAPE);
        if (data != null && !data.wearingElytra() && !state.isInvisible) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 0.0925F);
            poseStack.mulPose(Axis.XP.rotationDegrees(3.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            submitNodeCollector.submitModelPart(
                    this.cape.cloak, poseStack, RenderTypes.entitySolid(data.texture()), lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor
            );
            poseStack.popPose();
        }
    }
}
