// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/component/customization/ColorBox.java）
package com.aetherteam.aether.client.gui.component.customization;

import com.aetherteam.aether.client.gui.screen.perks.AetherCustomizationsScreen;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public abstract class ColorBox extends EditBox {
    protected final AetherCustomizationsScreen screen;
    protected boolean hasValidColor = false;

    public ColorBox(AetherCustomizationsScreen screen, Font font, int x, int y, int width, int height, Component message) {
        super(font, x, y, width, height, null, message);
        this.setMaxLength(6);
        this.screen = screen;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        if (this.getValue().length() == 6) {
            try {
                int decimal = Integer.parseInt(this.getValue(), 16);
                this.setTextColor(0xFF000000 | decimal);
                this.hasValidColor = true;
            } catch (NumberFormatException ignored) {
                this.setTextColor(0xFFE0E0E0);
                this.hasValidColor = false;
            }
        } else if (this.getValue().isEmpty()) {
            this.setTextColor(0xFFE0E0E0);
            this.hasValidColor = true;
        } else {
            this.setTextColor(0xFFE0E0E0);
            this.hasValidColor = false;
        }
        super.extractWidgetRenderState(guiGraphics, mouseX, mouseY, partialTicks);
    }

    public boolean hasValidColor() {
        return this.hasValidColor;
    }

    public abstract boolean hasTextChanged();
}
