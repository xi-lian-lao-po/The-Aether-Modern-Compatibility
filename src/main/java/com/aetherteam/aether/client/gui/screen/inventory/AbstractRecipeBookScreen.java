// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/inventory/AbstractRecipeBookScreen.java）
package com.aetherteam.aether.client.gui.screen.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

public abstract class AbstractRecipeBookScreen<T extends RecipeBookMenu, S extends RecipeBookComponent<T>> extends AbstractContainerScreen<T> implements RecipeUpdateListener, RecipeBookBehavior<T, AbstractRecipeBookScreen<T, S>> {
    protected final S recipeBookComponent;
    protected boolean widthTooNarrow;

    public AbstractRecipeBookScreen(T menu, S recipeBook, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.recipeBookComponent = recipeBook;
    }

    protected void initScreen(int leftOffset) {
        this.widthTooNarrow = this.width < 379;
        this.getRecipeBookComponent().init(this.width, this.height, this.getMinecraft(), this.widthTooNarrow);
        this.leftPos = this.getRecipeBookComponent().updateScreenPosition(this.width, this.getXSize());
        this.addRenderableWidget(new ImageButton(this.getGuiLeft() + leftOffset, this.height / 2 - 49, 20, 18, RecipeBookComponent.RECIPE_BUTTON_SPRITES, button -> {
            this.getRecipeBookComponent().toggleVisibility();
            this.leftPos = this.getRecipeBookComponent().updateScreenPosition(this.width, this.getXSize());
            button.setPosition(this.getGuiLeft() + leftOffset, this.height / 2 - 49);
        }));
        this.addWidget(this.getRecipeBookComponent());
        this.titleLabelX = (this.getXSize() - this.font.width(this.getTitle())) / 2;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        RecipeBookBehavior.super.containerTick(this);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        if (this.getRecipeBookComponent().isVisible() && this.widthTooNarrow) {
            this.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
        } else {
            super.extractContents(guiGraphics, mouseX, mouseY, partialTicks);
        }
        guiGraphics.nextStratum();
        this.getRecipeBookComponent().extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.ScreenEvent.Render.Foreground(this, guiGraphics, mouseX, mouseY, partialTicks));
        guiGraphics.nextStratum();
        this.extractCarriedItem(guiGraphics, mouseX, mouseY);
        this.extractSnapbackItem(guiGraphics);
        this.extractTooltip(guiGraphics, mouseX, mouseY);
        this.getRecipeBookComponent().extractTooltip(guiGraphics, mouseX, mouseY, this.hoveredSlot);
    }

    @Override
    protected void extractSlots(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractSlots(guiGraphics, mouseX, mouseY);
        this.getRecipeBookComponent().extractGhostRecipe(guiGraphics, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.getRecipeBookComponent().mouseClicked(event, doubleClick)) {
            this.setFocused(this.getRecipeBookComponent());
            return true;
        } else {
            return this.widthTooNarrow && this.getRecipeBookComponent().isVisible() || super.mouseClicked(event, doubleClick);
        }
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput type) {
        super.slotClicked(slot, slotId, mouseButton, type);
        RecipeBookBehavior.super.slotClicked(this, slot);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return !RecipeBookBehavior.super.keyPressed(this, event) || super.keyPressed(event);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop) {
        return RecipeBookBehavior.super.hasClickedOutside(this, mouseX, mouseY, guiLeft, guiTop);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return RecipeBookBehavior.super.charTyped(this, event) || super.charTyped(event);
    }

    @Override
    public void recipesUpdated() {
        RecipeBookBehavior.super.recipesUpdated(this);
    }

    @Override
    public void fillGhostRecipe(RecipeDisplay display) {
        this.getRecipeBookComponent().fillGhostRecipe(display);
    }

    @Override
    public S getRecipeBookComponent() {
        return this.recipeBookComponent;
    }
}
