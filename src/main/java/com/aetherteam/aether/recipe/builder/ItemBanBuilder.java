// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/builder/ItemBanBuilder.java）
package com.aetherteam.aether.recipe.builder;

import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aether.recipe.recipes.ban.ItemBanRecipe;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.biome.Biome;

import java.util.Optional;

public class ItemBanBuilder extends PlacementBanBuilder {
    private final Ingredient ingredient;

    public ItemBanBuilder(Ingredient ingredient, Optional<BlockStateIngredient> bypassBlock, Either<ResourceKey<Biome>, TagKey<Biome>> biome) {
        super(bypassBlock, biome);
        this.ingredient = ingredient;
    }

    public static PlacementBanBuilder recipe(Ingredient ingredient, Optional<BlockStateIngredient> bypassBlock, Either<ResourceKey<Biome>, TagKey<Biome>> biome) {
        return new ItemBanBuilder(ingredient, bypassBlock, biome);
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        output.accept(id, new ItemBanRecipe(this.getBiome(), this.getBypassBlock(), this.ingredient), null);
    }

    public void save(RecipeOutput output, Identifier id) {
        this.save(output, ResourceKey.create(Registries.RECIPE, id));
    }
}
