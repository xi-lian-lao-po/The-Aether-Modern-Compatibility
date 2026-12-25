// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/player/layer/PlayerWingsLayer.java）
package com.aetherteam.aether.client.renderer.player.layer;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.ValkyrieWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.AetherRenderStateData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class PlayerWingsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier VALKYRIE_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/valkyrie/valkyrie.png");
    private final ValkyrieWingsModel<AvatarRenderState> wings;

    public PlayerWingsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> entityRenderer, EntityModelSet modelSet) {
        super(entityRenderer);
        this.wings = new ValkyrieWingsModel<>(modelSet.bakeLayer(AetherModelLayers.VALKYRIE_ARMOR_WINGS));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        AetherRenderStateData.PlayerAetherRenderData data = state.getRenderData(AetherRenderStateData.PLAYER_DATA);
        if (data != null && data.hasFullValkyrieSet()) {
            this.setupWingRotation(data);
            submitNodeCollector.order(1).submitModel(
                    this.wings, state, poseStack, RenderTypes.entityCutout(VALKYRIE_TEXTURE), lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null
            );
        }
    }

    public void setupWingRotation(AetherRenderStateData.PlayerAetherRenderData data) {
        float sinage = data.wingRotation();
        if (!data.wingOnGroundOrFluid() && data.wingVehicleGrounded()) {
            sinage *= 1.5F;
        } else {
            sinage *= 0.3F;
        }

        this.wings.rightWing.yRot = 0.4F;
        this.wings.rightWing.zRot = 0.125F;
        this.wings.leftWing.yRot = -0.4F;
        this.wings.leftWing.zRot = -0.125F;

        if (data.isCrouching()) {
            this.wings.rightWing.xRot = 0.45F;
            this.wings.rightWing.y = 3.33F;
            this.wings.rightWing.z = 3.388F;
            this.wings.leftWing.xRot = 0.45F;
            this.wings.leftWing.y = 3.33F;
            this.wings.leftWing.z = 3.388F;
        } else {
            this.wings.rightWing.xRot = 0.0F;
            this.wings.rightWing.y = 3.5F;
            this.wings.rightWing.z = 3.375F;
            this.wings.leftWing.xRot = 0.0F;
            this.wings.leftWing.y = 3.5F;
            this.wings.leftWing.z = 3.375F;
        }

        float zDiv = data.wingOnGroundOrFluid() ? 8.0F : 3.0F;
        this.wings.rightWing.yRot -= Mth.sin(sinage) / 6.0F;
        this.wings.rightWing.zRot -= Mth.cos(sinage) / zDiv;
        this.wings.leftWing.yRot += Mth.sin(sinage) / 6.0F;
        this.wings.leftWing.zRot += Mth.cos(sinage) / zDiv;
    }
}
