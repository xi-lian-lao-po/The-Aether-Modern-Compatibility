// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/ZephyrTransparencyLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.model.ZephyrModel;
import com.aetherteam.aether.client.renderer.entity.state.ZephyrRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class ZephyrTransparencyLayer extends RenderLayer<ZephyrRenderState, EntityModel<ZephyrRenderState>> {
    private static final Identifier ZEPHYR_TRANSPARENCY_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/zephyr/zephyr_layer.png");
    private final ZephyrModel transparency;

    public ZephyrTransparencyLayer(RenderLayerParent<ZephyrRenderState, EntityModel<ZephyrRenderState>> entityRenderer, ZephyrModel transparencyModel) {
        super(entityRenderer);
        this.transparency = transparencyModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, ZephyrRenderState state, float yRot, float xRot) {
        if (!state.useClassicModel && !state.isInvisible) {
            submitNodeCollector.order(1).submitModel(
                    this.transparency, state, poseStack, RenderTypes.entityTranslucent(ZEPHYR_TRANSPARENCY_TEXTURE), lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor, null
            );
        }
    }
}
