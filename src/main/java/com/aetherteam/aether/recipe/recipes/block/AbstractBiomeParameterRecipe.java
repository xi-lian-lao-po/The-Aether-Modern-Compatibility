// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/recipes/block/AbstractBiomeParameterRecipe.java）
package com.aetherteam.aether.recipe.recipes.block;

import com.aetherteam.aether.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aether.compat.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public abstract class AbstractBiomeParameterRecipe extends AbstractBlockStateRecipe {
    private final Optional<Either<ResourceKey<Biome>, TagKey<Biome>>> biome;

    public AbstractBiomeParameterRecipe(RecipeType<? extends AbstractBlockStateRecipe> type, Optional<Either<ResourceKey<Biome>, TagKey<Biome>>> biome, BlockStateIngredient ingredient, BlockPropertyPair result, Optional<Identifier> function) {
        super(type, ingredient, result, function);
        this.biome = biome;
    }

    @Override
    public boolean matches(Level level, BlockPos pos, BlockState state) {
        if (this.biome.isPresent() && this.biome.get().left().isPresent()) {
            return super.matches(level, pos, state) && level.getBiome(pos).is(this.biome.get().left().get());
        } else if (this.biome.isPresent() && this.biome.get().right().isPresent()) {
            return super.matches(level, pos, state) && level.getBiome(pos).is(this.biome.get().right().get());
        } else {
            return super.matches(level, pos, state);
        }
    }

    public Optional<Either<ResourceKey<Biome>, TagKey<Biome>>> getBiome() {
        return this.biome;
    }
}
