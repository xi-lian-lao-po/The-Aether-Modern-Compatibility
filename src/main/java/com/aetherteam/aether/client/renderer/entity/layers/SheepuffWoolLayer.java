// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/layers/SheepuffWoolLayer.java）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.entity.model.SheepuffModel;
import com.aetherteam.aether.client.renderer.entity.model.SheepuffWoolModel;
import com.aetherteam.aether.client.renderer.entity.state.SheepuffRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class SheepuffWoolLayer extends RenderLayer<SheepuffRenderState, SheepuffModel> {
    private static final Identifier SHEEPUFF_WOOL_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/sheepuff/sheepuff_wool.png");
    private final SheepuffWoolModel wool;
    private final SheepuffWoolModel puffed;

    public SheepuffWoolLayer(RenderLayerParent<SheepuffRenderState, SheepuffModel> entityRenderer, SheepuffWoolModel woolModel, SheepuffWoolModel puffedModel) {
        super(entityRenderer);
        this.wool = woolModel;
        this.puffed = puffedModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, SheepuffRenderState state, float yRot, float xRot) {
        if (!state.isSheared) {
            SheepuffWoolModel woolModel = state.isPuffed ? this.puffed : this.wool;
            if (state.isInvisible) {
                if (state.appearsGlowing()) {
                    submitNodeCollector.order(1).submitModel(
                            woolModel, state, poseStack, RenderTypes.outline(SHEEPUFF_WOOL_TEXTURE), lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -16777216, null, state.outlineColor, null
                    );
                }
            } else {
                int color = state.isJebSheep ? state.getWoolColor() : state.sheepuffWoolColor;
                coloredCutoutModelCopyLayerRender(woolModel, SHEEPUFF_WOOL_TEXTURE, poseStack, submitNodeCollector, lightCoords, state, color, 1);
            }
        }
    }
}
