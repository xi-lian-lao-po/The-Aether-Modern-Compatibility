// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/menu/CustomBranding.java）
package com.aetherteam.aether.client.gui.screen.menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.function.BiConsumer;

public interface CustomBranding {
    boolean forEachLineBranding(boolean includeMC, boolean reverse, BiConsumer<Integer, String> lineConsumer, GuiGraphicsExtractor guiGraphics, int i);

    boolean forEachAboveCopyrightLineBranding(BiConsumer<Integer, String> lineConsumer, GuiGraphicsExtractor guiGraphics, int i);
}
