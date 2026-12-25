// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：将盔甲架装备的天境披风贴图映射至 26.1.2 鞘翅层）
package com.aetherteam.aether.mixin.mixins.client;

import com.aetherteam.aether.client.renderer.entity.state.AetherRenderStateData;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WingsLayer.class)
public class ElytraLayerMixin {
    @ModifyReturnValue(
            at = @At("RETURN"),
            method = "getPlayerElytraTexture(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)Lnet/minecraft/resources/Identifier;"
    )
    @Nullable
    private static Identifier getArmorStandCapeElytraTexture(@Nullable Identifier original, @Local(argsOnly = true) HumanoidRenderState state) {
        if (original == null && state instanceof ArmorStandRenderState armorStandState) {
            AetherRenderStateData.ArmorStandCapeData data = armorStandState.getRenderData(AetherRenderStateData.ARMOR_STAND_CAPE);
            if (data != null && data.wearingElytra() && data.texture() != null) {
                return data.texture();
            }
        }
        return original;
    }
}
