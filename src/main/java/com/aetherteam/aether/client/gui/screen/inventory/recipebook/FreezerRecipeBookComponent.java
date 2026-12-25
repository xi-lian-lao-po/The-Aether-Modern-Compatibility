// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/inventory/recipebook/FreezerRecipeBookComponent.java）
package com.aetherteam.aether.client.gui.screen.inventory.recipebook;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.client.AetherRecipeCategories;
import com.aetherteam.aether.inventory.menu.AbstractAetherFurnaceMenu;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.recipe.AetherRecipeBookCategories;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

import java.util.List;
import java.util.Optional;

public class FreezerRecipeBookComponent<T extends AbstractAetherFurnaceMenu> extends RecipeBookComponent<T> {
    private static final WidgetSprites FILTER_SPRITES = new WidgetSprites(
        Identifier.fromNamespaceAndPath(Aether.MODID, "recipe_book/freezer_filter_enabled"),
        Identifier.fromNamespaceAndPath(Aether.MODID, "recipe_book/freezer_filter_disabled"),
        Identifier.fromNamespaceAndPath(Aether.MODID, "recipe_book/freezer_filter_enabled_highlighted"),
        Identifier.fromNamespaceAndPath(Aether.MODID, "recipe_book/freezer_filter_disabled_highlighted")
    );
    private static final Component FILTER_NAME = Component.translatable("gui.aether.recipebook.toggleRecipes.freezable");

    private static final List<TabInfo> TABS = List.of(
        new TabInfo(new ItemStack(Items.COMPASS), Optional.empty(), AetherRecipeCategories.FREEZABLE_SEARCH),
        new TabInfo(AetherBlocks.BLUE_AERCLOUD.get().asItem(), AetherRecipeBookCategories.FREEZABLE_BLOCKS.get()),
        new TabInfo(AetherItems.ICE_RING.get(), AetherRecipeBookCategories.FREEZABLE_MISC.get())
    );

    public FreezerRecipeBookComponent(T menu) {
        super(menu, TABS);
    }

    @Override
    protected WidgetSprites getFilterButtonTextures() {
        return FILTER_SPRITES;
    }

    @Override
    protected boolean isCraftingSlot(Slot slot) {
        return slot.index >= 0 && slot.index <= 2;
    }

    @Override
    protected void fillGhostRecipe(GhostSlots ghostSlots, RecipeDisplay recipe, ContextMap context) {
        ghostSlots.setResult(this.menu.slots.get(2), context, recipe.result());
        if (recipe instanceof FurnaceRecipeDisplay furnaceRecipe) {
            ghostSlots.setInput(this.menu.slots.get(0), context, furnaceRecipe.ingredient());
            Slot fuelSlot = this.menu.slots.get(1);
            if (fuelSlot.getItem().isEmpty()) {
                ghostSlots.setInput(fuelSlot, context, furnaceRecipe.fuel());
            }
        }
    }

    @Override
    protected Component getRecipeFilterName() {
        return FILTER_NAME;
    }

    @Override
    protected void selectMatchingRecipes(RecipeCollection collection, StackedItemContents stackedContents) {
        collection.selectRecipes(stackedContents, display -> display instanceof FurnaceRecipeDisplay);
    }
}
