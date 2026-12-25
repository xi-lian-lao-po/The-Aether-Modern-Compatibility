// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/component/inventory/SunAltarSlider.java）
package com.aetherteam.aether.client.gui.component.inventory;

import com.aetherteam.aether.network.packet.serverbound.SunAltarUpdatePacket;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class SunAltarSlider extends AbstractSliderButton {
    private final int timeScale;

    public SunAltarSlider(int x, int y, int width, int height, Component title, double value, int timeScale) {
        super(x, y, width, height, title, value);
        this.timeScale = timeScale;
    }

    @Override
    protected void applyValue() {
        long time = (long) (this.value * this.timeScale);
        com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new SunAltarUpdatePacket(time, this.timeScale));
    }

    @Override
    protected void updateMessage() {
    }
}
