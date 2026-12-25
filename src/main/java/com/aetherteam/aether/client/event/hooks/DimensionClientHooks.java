// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/event/hooks/DimensionClientHooks.java）
package com.aetherteam.aether.client.event.hooks;

import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import com.aetherteam.aether.item.EquipmentUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.apache.commons.lang3.tuple.Triple;

import javax.annotation.Nullable;

public class DimensionClientHooks {

    @Nullable
    public static Float renderNearFog(Camera camera, float farDistance) {
        if (camera.entity().level() instanceof ClientLevel clientLevel) {
            if (clientLevel.dimension().equals(AetherDimensions.AETHER_LEVEL)) {
                FogType fluidState = camera.getFluidInCamera();
                if (fluidState == FogType.NONE) {
                    return farDistance / 2.0F;
                }
            }
        }
        return null;
    }

    @Nullable
    public static Float reduceLavaFog(Camera camera, float nearDistance) {
        if (camera.entity().level() instanceof ClientLevel) {
            if (camera.entity() instanceof LivingEntity livingEntity && EquipmentUtil.hasFullPhoenixSet(livingEntity)) {
                FogType fluidState = camera.getFluidInCamera();
                if (fluidState == FogType.LAVA) {
                    return nearDistance * 5.0F;
                }
            }
        }
        return null;
    }

    @Nullable
    public static Triple<Float, Float, Float> renderFogColors(Camera camera, float red, float green, float blue) {
        if (camera.entity().level() instanceof ClientLevel clientLevel) {
            if (clientLevel.dimension().equals(AetherDimensions.AETHER_LEVEL)) {
                double d0 = (camera.position().y() - (double) clientLevel.getMinY()) * 0.03125;
                FogType fluidState = camera.getFluidInCamera();
                if (d0 < 1.0 && fluidState != FogType.LAVA) {
                    if (d0 < 0.0) {
                        d0 = 0.0;
                    }
                    d0 = d0 * d0;
                    if (d0 != 0.0) {
                        return Triple.of((float) ((double) red / d0), (float) ((double) green / d0), (float) ((double) blue / d0));
                    }
                }
            }
        }
        return null;
    }

    @Nullable
    public static Triple<Float, Float, Float> adjustWeatherFogColors(Camera camera, float red, float green, float blue) {
        if (camera.entity().level() instanceof ClientLevel clientLevel) {
            if (clientLevel.dimension().equals(AetherDimensions.AETHER_LEVEL)) {
                FogType fluidState = camera.getFluidInCamera();
                if (fluidState == FogType.NONE) {
                    int fogColor = clientLevel.environmentAttributes().getValue(EnvironmentAttributes.FOG_COLOR, camera.position());
                    float defaultRed = ARGB.redFloat(fogColor);
                    float defaultGreen = ARGB.greenFloat(fogColor);
                    float defaultBlue = ARGB.blueFloat(fogColor);
                    float rainLevel = clientLevel.getRainLevel(1.0F);
                    if (rainLevel > 0.0) {
                        float f14 = 1.0F + rainLevel * 0.8F;
                        float f17 = 1.0F + rainLevel * 0.56F;
                        red *= f14;
                        green *= f14;
                        blue *= f17;
                    }
                    float thunderLevel = clientLevel.getThunderLevel(1.0F);
                    if (thunderLevel > 0.0) {
                        float f18 = 1.0F + thunderLevel * 0.66F;
                        float f19 = 1.0F + thunderLevel * 0.76F;
                        red *= f18;
                        green *= f18;
                        blue *= f19;
                    }
                    red = Math.min(red, defaultRed);
                    green = Math.min(green, defaultGreen);
                    blue = Math.min(blue, defaultBlue);
                    return Triple.of(red, green, blue);
                }
            }
        }
        return null;
    }

    public static void tickTime() {
        // 26.1.2 客户端时间由 WorldClock / ClientClockManager 统一同步，无需手动推进 dayTime
    }
}
