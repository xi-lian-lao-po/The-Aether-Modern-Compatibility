// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/player/layer/PlayerHaloLayer.java）
package com.aetherteam.aether.client.renderer.player.layer;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.HaloModel;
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

public class PlayerHaloLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier PLAYER_HALO_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/perks/halo.png");
    private static final Identifier PLAYER_HALO_GRAYSCALE_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/perks/halo_grayscale.png");
    private final HaloModel<AvatarRenderState> playerHalo;

    public PlayerHaloLayer(RenderLayerParent<AvatarRenderState, PlayerModel> entityRenderer, EntityModelSet modelSet) {
        super(entityRenderer);
        this.playerHalo = new HaloModel<>(modelSet.bakeLayer(AetherModelLayers.PLAYER_HALO));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }
        AetherRenderStateData.PlayerAetherRenderData data = state.getRenderData(AetherRenderStateData.PLAYER_DATA);
        if (data != null && data.hasHalo()) {
            this.playerHalo.halo.yRot = this.getParentModel().head.yRot;
            this.playerHalo.halo.xRot = this.getParentModel().head.xRot;
            this.playerHalo.halo.y = data.isCrouching() ? 4.2F : 0.0F;
            Identifier texture = data.hasHaloColor() ? PLAYER_HALO_GRAYSCALE_LOCATION : PLAYER_HALO_LOCATION;
            int color = data.hasHaloColor() ? data.haloColor() : -1;
            submitNodeCollector.order(1).submitModelPart(
                    this.playerHalo.halo, poseStack, RenderTypes.entityTranslucent(texture), lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, color, null, state.outlineColor
            );
        }
    }
}
