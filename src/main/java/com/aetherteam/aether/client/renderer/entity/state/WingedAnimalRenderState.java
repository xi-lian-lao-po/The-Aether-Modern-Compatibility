// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：实体渲染状态类）
package com.aetherteam.aether.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WingedAnimalRenderState extends LivingEntityRenderState {
    public float wingAngle;
    public float wingFold;
    public boolean isEntityOnGround = true;
}
