// 天境 I 26.1.2 迁移说明：26.1.2 中 LevelRenderer 已移除 starBuffer/skyBuffer/cloudBuffer/prevCloudsType/generateClouds/buildClouds，改由 SkyRenderer 与 CloudRenderer 托管，此 Accessor 已废弃（勿注册进 mixins.json）
package com.aetherteam.aether.mixin.mixins.client.accessor;

public interface LevelRendererAccessor {
}
