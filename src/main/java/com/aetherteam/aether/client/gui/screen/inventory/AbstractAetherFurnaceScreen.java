// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/inventory/AbstractAetherFurnaceScreen.java）
package com.aetherteam.aether.client.gui.screen.inventory;

import com.aetherteam.aether.inventory.menu.AbstractAetherFurnaceMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public abstract class AbstractAetherFurnaceScreen<T extends AbstractAetherFurnaceMenu> extends AbstractRecipeBookScreen<T, RecipeBookComponent<T>> {
    private final Identifier texture;
    private final Identifier litProgressSprite;
    private final Identifier burnProgressSprite;

    public AbstractAetherFurnaceScreen(T menu, RecipeBookComponent<T> recipeBook, Inventory playerInventory, Component title, Identifier texture, Identifier litProgressSprite, Identifier burnProgressSprite) {
        super(menu, recipeBook, playerInventory, title);
        this.texture = texture;
        this.litProgressSprite = litProgressSprite;
        this.burnProgressSprite = burnProgressSprite;
    }

    @Override
    public void init() {
        super.init();
        this.initScreen(20);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
        int left = this.getGuiLeft();
        int top = this.getGuiTop();
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, left, top, 0.0F, 0.0F, this.getXSize(), this.getYSize(), 256, 256);
        if (this.getMenu().isLit()) {
            int litProgress = this.getMenu().getLitProgress() + 1;
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.litProgressSprite, 14, 14, 0, 14 - litProgress, left + 57, top + 36 + 13 - litProgress, 14, litProgress);
        }
        int burnProgress = this.getMenu().getBurnProgress();
        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.burnProgressSprite, 24, 16, 0, 0, left + 79, top + 34, burnProgress + 1, 16);
    }
}
