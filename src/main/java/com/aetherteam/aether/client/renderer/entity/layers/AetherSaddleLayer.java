// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：替代已移除的原版 SaddleLayer）
package com.aetherteam.aether.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

import java.util.function.Predicate;

public class AetherSaddleLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private final M saddleModel;
    private final Identifier texture;
    private final Predicate<S> isSaddled;

    public AetherSaddleLayer(RenderLayerParent<S, M> renderer, M saddleModel, Identifier texture, Predicate<S> isSaddled) {
        super(renderer);
        this.saddleModel = saddleModel;
        this.texture = texture;
        this.isSaddled = isSaddled;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        if (this.isSaddled.test(state)) {
            coloredCutoutModelCopyLayerRender(this.saddleModel, this.texture, poseStack, submitNodeCollector, lightCoords, state, -1, 1);
        }
    }
}
