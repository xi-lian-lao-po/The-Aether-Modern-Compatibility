// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/client/AdvancementToastMixin.java）
package com.aetherteam.aether.mixin.mixins.client;

import com.aetherteam.aether.api.AetherAdvancementSoundOverrides;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AdvancementToast.class)
public class AdvancementToastMixin {
    @Final
    @Shadow
    private AdvancementHolder advancement;

    // 26.1.2 由 Toast#getSoundEvent() 提供弹窗音效覆盖入口
    @ModifyReturnValue(at = @At("RETURN"), method = "getSoundEvent()Lnet/minecraft/sounds/SoundEvent;")
    private SoundEvent aether$overrideSoundEvent(SoundEvent original) {
        if (this.advancement != null) {
            SoundEvent soundOverride = AetherAdvancementSoundOverrides.retrieveOverride(this.advancement);
            if (soundOverride != null) {
                return soundOverride == SoundEvents.EMPTY ? null : soundOverride;
            }
        }
        return original;
    }
}
