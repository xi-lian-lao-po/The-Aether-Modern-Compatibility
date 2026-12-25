// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：integration/jei/categories/block/AbstractAetherBlockStateRecipeCategory.java）
package com.aetherteam.aether.integration.jei.categories.block;

import com.aetherteam.aether.compat.nitrogen.integration.jei.categories.block.AbstractBlockStateRecipeCategory;
import com.aetherteam.aether.compat.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public abstract class AbstractAetherBlockStateRecipeCategory<T extends AbstractBlockStateRecipe> extends AbstractBlockStateRecipeCategory<T> {
    public AbstractAetherBlockStateRecipeCategory(String id, Identifier uid, IDrawable background, IDrawable icon, RecipeType<T> recipeType, IPlatformFluidHelper<?> fluidHelper) {
        super(recipeType, Component.translatable("gui.aether.jei." + id), icon, fluidHelper);
    }
}
