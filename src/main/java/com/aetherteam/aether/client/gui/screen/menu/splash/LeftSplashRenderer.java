// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/menu/splash/LeftSplashRenderer.java）
package com.aetherteam.aether.client.gui.screen.menu.splash;

import com.aetherteam.aether.client.gui.screen.menu.CustomPosition;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.network.chat.Component;

public class LeftSplashRenderer extends SplashRenderer implements CustomPosition {
    public LeftSplashRenderer(Component splash) {
        super(splash);
    }

    @Override
    public float getXOffset(float x) {
        return 267.0F;
    }

    @Override
    public float getYOffset(float y) {
        return 58.0F;
    }
}
