// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/component/customization/HaloCustomizationButton.java）
package com.aetherteam.aether.client.gui.component.customization;

import com.aetherteam.aether.client.gui.screen.perks.AetherCustomizationsScreen;
import com.aetherteam.aether.perk.CustomizationsOptions;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;

public class HaloCustomizationButton extends CustomizationButton {
    public HaloCustomizationButton(AetherCustomizationsScreen screen, ButtonType buttonType, ColorBox colorBox, int x, int y, int width, int height, WidgetSprites sprites, OnPress onPress, Component message) {
        super(screen, buttonType, colorBox, x, y, width, height, sprites, onPress, message);
    }

    @Override
    public boolean isActive() {
        if (this.buttonType == ButtonType.SAVE) {
            return super.isActive() && ((this.colorBox.hasValidColor() && this.colorBox.hasTextChanged()) || (this.screen.haloEnabled != CustomizationsOptions.INSTANCE.isHaloEnabled()));
        } else {
            return super.isActive() && (this.colorBox.hasTextChanged() || (this.screen.haloEnabled != CustomizationsOptions.INSTANCE.isHaloEnabled()));
        }
    }
}
