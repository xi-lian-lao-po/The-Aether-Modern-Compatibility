// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：气球兔渲染状态）
package com.aetherteam.aether.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AerbunnyRenderState extends LivingEntityRenderState {
    public float puffiness;
    public boolean onGround = true;
    public double deltaMovementY;
}
