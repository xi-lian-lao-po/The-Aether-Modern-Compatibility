// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/player/layer/DeveloperGlowLayer.java）
package com.aetherteam.aether.client.renderer.player.layer;

import com.aetherteam.aether.client.renderer.entity.state.AetherRenderStateData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class DeveloperGlowLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public DeveloperGlowLayer(RenderLayerParent<AvatarRenderState, PlayerModel> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }
        AetherRenderStateData.PlayerAetherRenderData data = state.getRenderData(AetherRenderStateData.PLAYER_DATA);
        if (data != null && data.hasDeveloperGlow()) {
            Identifier skinTexture = state.skin.body().texturePath();
            submitNodeCollector.order(1).submitModel(
                    this.getParentModel(), state, poseStack, RenderTypes.eyes(skinTexture), 15728640, OverlayTexture.NO_OVERLAY, data.developerGlowColor(), null, state.outlineColor, null
            );
        }
    }
}
