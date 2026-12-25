// 访问 TitleScreen 标语与淡入动画字段
package com.aetherteam.aether.mixin.mixins.client.accessor;

import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TitleScreen.class)
public interface CumulusTitleScreenAccessor {
    @Accessor("splash") SplashRenderer cumulus$getSplash();
    @Accessor("splash") void cumulus$setSplash(SplashRenderer splash);
    @Mutable @Accessor("fading") void cumulus$setFading(boolean fading);
    @Accessor("fadeInStart") void cumulus$setFadeInStart(long fadeInStart);
}
