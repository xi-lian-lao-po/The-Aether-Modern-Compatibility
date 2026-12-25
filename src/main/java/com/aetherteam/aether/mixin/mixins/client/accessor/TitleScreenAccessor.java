// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/client/accessor/TitleScreenAccessor.java）
package com.aetherteam.aether.mixin.mixins.client.accessor;

import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TitleScreen.class)
public interface TitleScreenAccessor {
    @Accessor("splash")
    SplashRenderer aether$getSplash();

    @Accessor("splash")
    void aether$setSplash(SplashRenderer splash);

    @Mutable
    @Accessor("fading")
    void aether$setFading(boolean fading);

    @Accessor("logoRenderer")
    LogoRenderer aether$getLogoRenderer();

    @Mutable
    @Accessor("logoRenderer")
    void aether$setLogoRenderer(LogoRenderer splash);

    @Invoker
    Component callGetMultiplayerDisabledReason();
}
