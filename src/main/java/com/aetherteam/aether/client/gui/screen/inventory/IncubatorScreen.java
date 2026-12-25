// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/inventory/IncubatorScreen.java）
package com.aetherteam.aether.client.gui.screen.inventory;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.gui.screen.inventory.recipebook.IncubatorRecipeBookComponent;
import com.aetherteam.aether.inventory.menu.IncubatorMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class IncubatorScreen extends AbstractRecipeBookScreen<IncubatorMenu, IncubatorRecipeBookComponent> {
    private static final Identifier INCUBATOR_GUI_TEXTURES = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/menu/incubator.png");
    private static final Identifier LIT_PROGRESS_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "menu/lit_progress");
    private static final Identifier INCUBATION_PROGRESS_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "menu/incubation_progress");

    public IncubatorScreen(IncubatorMenu menu, Inventory playerInventory, Component title) {
        super(menu, new IncubatorRecipeBookComponent(menu), playerInventory, title);
    }

    @Override
    public void init() {
        super.init();
        this.initScreen(37);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
        int left = this.getGuiLeft();
        int top = this.getGuiTop();
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, INCUBATOR_GUI_TEXTURES, left, top, 0.0F, 0.0F, this.getXSize(), this.getYSize(), 256, 256);
        if (this.getMenu().isIncubating()) {
            int incubationTimeRemaining = this.getMenu().getIncubationTimeRemaining() + 1;
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, LIT_PROGRESS_TEXTURE, 14, 14, 0, 14 - incubationTimeRemaining, left + 74, top + 36 + 13 - incubationTimeRemaining, 14, incubationTimeRemaining);
        }
        int incubationProgressScaled = this.getMenu().getIncubationProgressScaled();
        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, INCUBATION_PROGRESS_TEXTURE, 10, 54, 0, 54 - incubationProgressScaled, left + 103, top + 15 + 55 - incubationProgressScaled, 10, incubationProgressScaled);
    }
}
