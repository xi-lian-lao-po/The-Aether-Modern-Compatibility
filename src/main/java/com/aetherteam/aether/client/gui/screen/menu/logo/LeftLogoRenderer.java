// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/menu/logo/LeftLogoRenderer.java）
package com.aetherteam.aether.client.gui.screen.menu.logo;

import com.aetherteam.aether.client.gui.screen.menu.CustomPosition;
import net.minecraft.client.gui.components.LogoRenderer;

public class LeftLogoRenderer extends LogoRenderer implements CustomPosition {
    public int screenWidth;

    public LeftLogoRenderer(boolean keepLogoThroughFade) {
        super(keepLogoThroughFade);
    }

    @Override
    public float getXOffset(float x) {
        return x - (this.screenWidth / 2) + 144;
    }

    @Override
    public float getYOffset(float y) {
        return y - 11;
    }
}
