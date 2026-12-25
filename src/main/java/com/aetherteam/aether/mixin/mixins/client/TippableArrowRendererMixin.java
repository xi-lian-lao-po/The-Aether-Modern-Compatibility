// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/client/TippableArrowRendererMixin.java）
package com.aetherteam.aether.mixin.mixins.client;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.client.renderer.entity.state.TippableArrowRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

@Mixin(TippableArrowRenderer.class)
public class TippableArrowRendererMixin {
    @Unique
    private static final Identifier FLAMING_ARROW_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/projectile/flaming_arrow.png");
    @Unique
    private static final Map<TippableArrowRenderState, Boolean> AETHER$PHOENIX_ARROW_STATES = Collections.synchronizedMap(new WeakHashMap<>());

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/projectile/arrow/Arrow;Lnet/minecraft/client/renderer/entity/state/TippableArrowRenderState;F)V",
        at = @At("TAIL")
    )
    private void aether$extractPhoenixArrow(Arrow entity, TippableArrowRenderState state, float partialTicks, CallbackInfo ci) {
        if (entity.hasData(AetherDataAttachments.PHOENIX_ARROW) && entity.getData(AetherDataAttachments.PHOENIX_ARROW).isPhoenixArrow() && entity.getColor() <= 0) {
            AETHER$PHOENIX_ARROW_STATES.put(state, Boolean.TRUE);
        } else {
            AETHER$PHOENIX_ARROW_STATES.remove(state);
        }
    }

    @ModifyReturnValue(
        at = @At("RETURN"),
        method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/TippableArrowRenderState;)Lnet/minecraft/resources/Identifier;"
    )
    private Identifier getTextureLocation(Identifier original, @Local(ordinal = 0, argsOnly = true) TippableArrowRenderState state) {
        if (Boolean.TRUE.equals(AETHER$PHOENIX_ARROW_STATES.get(state))) {
            return FLAMING_ARROW_LOCATION;
        }
        return original;
    }
}
