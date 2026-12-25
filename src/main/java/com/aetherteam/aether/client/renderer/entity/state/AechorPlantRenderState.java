// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：毒刺植物渲染状态）
package com.aetherteam.aether.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AechorPlantRenderState extends LivingEntityRenderState {
    public int hurtTime;
    public boolean targetingEntity;
    public float size;
    public float shadowRadiusValue;
}
