// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/recipes/block/IcestoneFreezableRecipe.java）
package com.aetherteam.aether.recipe.recipes.block;

import com.aetherteam.aether.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aether.compat.nitrogen.recipe.input.BlockStateRecipeInput;
import com.aetherteam.aether.compat.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import com.aetherteam.aether.recipe.AetherRecipeSerializers;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.Optional;

public class IcestoneFreezableRecipe extends AbstractBlockStateRecipe {
    public IcestoneFreezableRecipe(BlockStateIngredient ingredient, BlockPropertyPair result, Optional<Identifier> function) {
        super(AetherRecipeTypes.ICESTONE_FREEZABLE.get(), ingredient, result, function);
    }

    @Override
    public RecipeSerializer<? extends Recipe<BlockStateRecipeInput>> getSerializer() {
        return AetherRecipeSerializers.ICESTONE_FREEZABLE.get();
    }
}
