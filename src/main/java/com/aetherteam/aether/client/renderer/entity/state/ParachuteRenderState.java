// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：降落伞渲染状态）
package com.aetherteam.aether.client.renderer.entity.state;

import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class ParachuteRenderState extends EntityRenderState {
    public boolean hasPassenger;
    public float passengerYRot;
    public final MovingBlockRenderState movingBlockRenderState = new MovingBlockRenderState();
}
