// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：inventory/menu/IncubatorMenu.java）
package com.aetherteam.aether.inventory.menu;

import com.aetherteam.aether.data.resources.registries.AetherDataMaps;
import com.aetherteam.aether.inventory.AetherRecipeBookTypes;
import com.aetherteam.aether.inventory.menu.slot.IncubatorFuelSlot;
import com.aetherteam.aether.inventory.menu.slot.IncubatorItemSlot;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.aetherteam.aether.recipe.recipes.item.IncubationRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Objects;

/**
 * 孵化器容器菜单。
 */
public class IncubatorMenu extends RecipeBookMenu {
    public final Container container;
    public final ContainerData data;
    public final Level level;

    public IncubatorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(2), new SimpleContainerData(7));
    }

    public IncubatorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(AetherMenuTypes.INCUBATOR.get(), containerId);
        checkContainerSize(container, 2);
        checkContainerDataCount(data, 7);
        this.container = container;
        this.data = data;
        this.level = playerInventory.player.level();
        this.addSlot(new IncubatorItemSlot(this, container, 0, 73, 17, playerInventory.player));
        this.addSlot(new IncubatorFuelSlot(this, container, 1, 73, 53));
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.addDataSlots(data);
    }

    @Override
    public void fillCraftSlotsStackedContents(StackedItemContents stackedContents) {
        if (this.container instanceof StackedContentsCompatible stackedContentsCompatible) {
            stackedContentsCompatible.fillStackedContents(stackedContents);
        }
    }

    @Override
    public RecipeBookMenu.PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear, RecipeHolder<?> recipe, ServerLevel level, Inventory inventory) {
        final List<Slot> slotsToClear = List.of(this.getSlot(0));
        return ServerPlaceRecipe.placeRecipe(new ServerPlaceRecipe.CraftingMenuAccess<IncubationRecipe>() {
            {
                Objects.requireNonNull(IncubatorMenu.this);
            }

            @Override
            public void fillCraftSlotsStackedContents(StackedItemContents stackedContents) {
                IncubatorMenu.this.fillCraftSlotsStackedContents(stackedContents);
            }

            @Override
            public void clearCraftingContent() {
                slotsToClear.forEach(s -> s.set(ItemStack.EMPTY));
            }

            @Override
            public boolean recipeMatches(RecipeHolder<IncubationRecipe> recipeHolder) {
                return recipeHolder.value().matches(new SingleRecipeInput(IncubatorMenu.this.container.getItem(0)), level);
            }
        }, 1, 1, slotsToClear, slotsToClear, inventory, (RecipeHolder<IncubationRecipe>) recipe, useMaxItems, allowDroppingItemsToClear);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemStack1 = slot.getItem();
            itemStack = itemStack1.copy();
            if (index != 1 && index != 0) {
                if (this.canIncubate(itemStack1)) {
                    if (!this.moveItemStackTo(itemStack1, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.isFuel(itemStack1)) {
                    if (!this.moveItemStackTo(itemStack1, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 2 && index < 29) {
                    if (!this.moveItemStackTo(itemStack1, 29, 38, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 29 && index < 38 && !this.moveItemStackTo(itemStack1, 2, 29, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack1, 2, 38, false)) {
                return ItemStack.EMPTY;
            }
            if (itemStack1.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (itemStack1.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, itemStack1);
        }
        return itemStack;
    }

    protected boolean canIncubate(ItemStack stack) {
        if (this.level instanceof ServerLevel serverLevel) {
            return serverLevel.recipeAccess().getRecipeFor(AetherRecipeTypes.INCUBATION.get(), new SingleRecipeInput(stack), serverLevel).isPresent();
        }
        return false;
    }

    public boolean isFuel(ItemStack stack) {
        return stack.typeHolder().getData(AetherDataMaps.INCUBATOR_FUEL) != null;
    }

    public int getIncubationProgressScaled() {
        return this.data.get(3) != 0 ? (this.data.get(2) * 54) / this.data.get(3) : 0;
    }

    public boolean isIncubating() {
        return this.data.get(0) > 0;
    }

    public int getIncubationTimeRemaining() {
        int i = this.data.get(1);
        if (i == 0) {
            i = 1000;
        }
        return (this.data.get(0) * 11) / i;
    }

    public BlockPos getIncubatorPos() {
        int x = this.data.get(4);
        int y = this.data.get(5);
        int z = this.data.get(6);
        return new BlockPos(x, y, z);
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return AetherRecipeBookTypes.INCUBATOR;
    }
}
