// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/inventory/RecipeBookBehavior.java）
package com.aetherteam.aether.client.gui.screen.inventory;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;

public interface RecipeBookBehavior<T extends RecipeBookMenu, V extends AbstractContainerScreen<T> & RecipeUpdateListener> {
    RecipeBookComponent<T> getRecipeBookComponent();

    default void containerTick(V screen) {
        this.getRecipeBookComponent().tick();
    }

    default void slotClicked(V screen, Slot slot) {
        this.getRecipeBookComponent().slotClicked(slot);
    }

    default boolean keyPressed(V screen, KeyEvent event) {
        return !this.getRecipeBookComponent().keyPressed(event);
    }

    default boolean hasClickedOutside(V screen, double mouseX, double mouseY, int guiLeft, int guiTop) {
        boolean flag = mouseX < (double) guiLeft || mouseY < (double) guiTop || mouseX >= (double) (guiLeft + screen.getXSize()) || mouseY >= (double) (guiTop + screen.getYSize());
        return this.getRecipeBookComponent().hasClickedOutside(mouseX, mouseY, screen.getGuiLeft(), screen.getGuiTop(), screen.getXSize(), screen.getYSize()) && flag;
    }

    default boolean charTyped(V screen, CharacterEvent event) {
        return this.getRecipeBookComponent().charTyped(event);
    }

    default void recipesUpdated(V screen) {
        this.getRecipeBookComponent().recipesUpdated();
    }
}
