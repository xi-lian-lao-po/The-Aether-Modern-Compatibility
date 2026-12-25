// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：恐鸟渲染状态）
package com.aetherteam.aether.client.renderer.entity.state;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class MoaRenderState extends BipedBirdRenderState {
    public boolean isSitting;
    public boolean isSaddled;
    public boolean renderLegs = true;
    @Nullable
    public Identifier emissiveTexture;
    @Nullable
    public Identifier texture;
    @Nullable
    public Identifier hatTexture;
    @Nullable
    public Identifier hatEmissiveTexture;
    @Nullable
    public Identifier saddleTexture;
    @Nullable
    public Identifier saddleEmissiveTexture;
}
