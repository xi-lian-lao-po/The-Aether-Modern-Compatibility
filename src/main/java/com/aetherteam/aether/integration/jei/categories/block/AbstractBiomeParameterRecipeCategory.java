// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：integration/jei/categories/block/AbstractBiomeParameterRecipeCategory.java）
package com.aetherteam.aether.integration.jei.categories.block;

import com.aetherteam.aether.integration.jei.categories.BiomeTooltip;
import com.aetherteam.aether.recipe.recipes.block.AbstractBiomeParameterRecipe;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public abstract class AbstractBiomeParameterRecipeCategory<T extends AbstractBiomeParameterRecipe> extends AbstractAetherBlockStateRecipeCategory<T> implements BiomeTooltip {
    public AbstractBiomeParameterRecipeCategory(String id, Identifier uid, IDrawable background, IDrawable icon, RecipeType<T> recipeType, IPlatformFluidHelper<?> fluidHelper) {
        super(id, uid, background, icon, recipeType, fluidHelper);
    }

    @Override
    protected void populateAdditionalInformation(T recipe, ITooltipBuilder tooltip) {
        if (Minecraft.getInstance().level != null && recipe.getBiome().isPresent()) {
            this.populateBiomeInformation(recipe.getBiome().get().left().orElse(null), recipe.getBiome().get().right().orElse(null), tooltip);
        }
    }
}
