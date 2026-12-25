// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：闪电飞刀渲染状态）
package com.aetherteam.aether.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public class LightningKnifeRenderState extends EntityRenderState {
    public float yRot;
    public float xRot;
    public final ItemStackRenderState item = new ItemStackRenderState();
}
