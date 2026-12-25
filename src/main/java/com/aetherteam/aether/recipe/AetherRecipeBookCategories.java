// 天境 I 26.1.2 新增配方书分类注册（基于 26.1.2 RecipeBookCategory 标准）
package com.aetherteam.aether.recipe;

import com.aetherteam.aether.Aether;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AetherRecipeBookCategories {
    public static final DeferredRegister<RecipeBookCategory> RECIPE_BOOK_CATEGORIES = DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, Aether.MODID);

    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> ENCHANTING_FOOD = RECIPE_BOOK_CATEGORIES.register("enchanting_food", RecipeBookCategory::new);
    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> ENCHANTING_BLOCKS = RECIPE_BOOK_CATEGORIES.register("enchanting_blocks", RecipeBookCategory::new);
    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> ENCHANTING_MISC = RECIPE_BOOK_CATEGORIES.register("enchanting_misc", RecipeBookCategory::new);
    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> ENCHANTING_REPAIR = RECIPE_BOOK_CATEGORIES.register("enchanting_repair", RecipeBookCategory::new);
    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> FREEZABLE_BLOCKS = RECIPE_BOOK_CATEGORIES.register("freezable_blocks", RecipeBookCategory::new);
    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> FREEZABLE_MISC = RECIPE_BOOK_CATEGORIES.register("freezable_misc", RecipeBookCategory::new);
    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> INCUBATION_MISC = RECIPE_BOOK_CATEGORIES.register("incubation_misc", RecipeBookCategory::new);
}
