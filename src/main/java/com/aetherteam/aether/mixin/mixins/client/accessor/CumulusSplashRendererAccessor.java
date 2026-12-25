// 访问 SplashRenderer 标语文本字段
package com.aetherteam.aether.mixin.mixins.client.accessor;

import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SplashRenderer.class)
public interface CumulusSplashRendererAccessor {
    @Accessor("splash") Component cumulus$getSplash();
    @Mutable @Accessor("splash") void cumulus$setSplash(Component splash);
}
