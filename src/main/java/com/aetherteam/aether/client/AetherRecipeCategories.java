// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/AetherRecipeCategories.java）
package com.aetherteam.aether.client;

import com.aetherteam.aether.recipe.AetherRecipeBookCategories;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.neoforged.neoforge.client.event.RegisterRecipeBookSearchCategoriesEvent;

public class AetherRecipeCategories {
    public static final ExtendedRecipeBookCategory ENCHANTING_SEARCH = new ExtendedRecipeBookCategory() {};
    public static final ExtendedRecipeBookCategory FREEZABLE_SEARCH = new ExtendedRecipeBookCategory() {};
    public static final ExtendedRecipeBookCategory INCUBATION_SEARCH = new ExtendedRecipeBookCategory() {};

    public static void registerRecipeCategories(RegisterRecipeBookSearchCategoriesEvent event) {
        event.register(ENCHANTING_SEARCH,
            AetherRecipeBookCategories.ENCHANTING_FOOD.get(),
            AetherRecipeBookCategories.ENCHANTING_BLOCKS.get(),
            AetherRecipeBookCategories.ENCHANTING_MISC.get(),
            AetherRecipeBookCategories.ENCHANTING_REPAIR.get());
        event.register(FREEZABLE_SEARCH,
            AetherRecipeBookCategories.FREEZABLE_BLOCKS.get(),
            AetherRecipeBookCategories.FREEZABLE_MISC.get());
        event.register(INCUBATION_SEARCH,
            AetherRecipeBookCategories.INCUBATION_MISC.get());
    }
}
