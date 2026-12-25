// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：滑行魔石渲染状态）
package com.aetherteam.aether.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SliderRenderState extends LivingEntityRenderState {
    public boolean isAwake;
    public boolean isCritical;
    public boolean isDeadOrDying;
    public float hurtAngle;
    public float hurtAngleX;
    public float hurtAngleZ;
    public float bbHeight;
}
