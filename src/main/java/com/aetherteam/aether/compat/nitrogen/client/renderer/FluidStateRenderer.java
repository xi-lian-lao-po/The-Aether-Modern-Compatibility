// 内置 Nitrogen 流体状态画中画渲染器
package com.aetherteam.aether.compat.nitrogen.client.renderer;

import com.aetherteam.aether.compat.nitrogen.client.renderer.state.FluidStateRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;

public class FluidStateRenderer extends PictureInPictureRenderer<FluidStateRenderState> {

    public FluidStateRenderer(MultiBufferSource.BufferSource source) {
        super(source);
    }

    @Override
    public Class<FluidStateRenderState> getRenderStateClass() {
        return FluidStateRenderState.class;
    }

    @Override
    protected void renderToTexture(FluidStateRenderState state, PoseStack stack) {

    }

    @Override
    protected String getTextureLabel() {
        return "FluidState";
    }
}
