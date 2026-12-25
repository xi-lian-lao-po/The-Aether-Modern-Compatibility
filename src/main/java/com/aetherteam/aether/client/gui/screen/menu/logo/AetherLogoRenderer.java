// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/menu/logo/AetherLogoRenderer.java）
package com.aetherteam.aether.client.gui.screen.menu.logo;

import com.aetherteam.aether.Aether;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class AetherLogoRenderer extends LogoRenderer {
    private static final Identifier AETHER_LOGO = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/title/aether.png");
    private final boolean keepLogoThroughFade;
    private final boolean alignedLeft;

    public AetherLogoRenderer(boolean keepLogoThroughFade, boolean alignedLeft) {
        super(keepLogoThroughFade);
        this.keepLogoThroughFade = keepLogoThroughFade;
        this.alignedLeft = alignedLeft;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int screenWidth, float transparency) {
        this.extractRenderState(guiGraphics, screenWidth, transparency, 30);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int screenWidth, float transparency, int height) {
        int color = ARGB.white(this.keepLogoThroughFade ? 1.0F : transparency);
        int logoX = this.alignedLeft ? 28 : (int) ((screenWidth / 2.0F - (190.0F / 2.0F)));
        int logoY = this.alignedLeft ? 25 : 36;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, AETHER_LOGO, logoX, logoY, 0.0F, 0.0F, 190, 38, 190, 38, color);
    }
}
