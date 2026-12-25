// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/recipes/ban/AbstractPlacementBanRecipe.java）
package com.aetherteam.aether.recipe.recipes.ban;

import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.Optional;
import java.util.function.Predicate;

public abstract class AbstractPlacementBanRecipe<T, S extends Predicate<T>, R extends RecipeInput> implements Recipe<R> {
    protected final RecipeType<? extends Recipe<R>> type;
    private final Either<ResourceKey<Biome>, TagKey<Biome>> biome;
    protected final Optional<BlockStateIngredient> bypassBlock;
    protected final S ingredient;

    public AbstractPlacementBanRecipe(RecipeType<? extends Recipe<R>> type, Either<ResourceKey<Biome>, TagKey<Biome>> biome, Optional<BlockStateIngredient> bypassBlock, S ingredient) {
        this.type = type;
        this.biome = biome;
        this.bypassBlock = bypassBlock;
        this.ingredient = ingredient;
    }

    public boolean matches(Level level, BlockPos pos, T object) {
        if (this.bypassBlock.isEmpty() || this.bypassBlock.get().isEmpty() || !this.bypassBlock.get().test(level.getBlockState(pos))) {
            if (this.biome.left().isPresent()) {
                return this.getIngredient().test(object) && level.getBiome(pos).is(this.biome.left().get());
            } else if (this.biome.right().isPresent()) {
                return this.getIngredient().test(object) && level.getBiome(pos).is(this.biome.right().get());
            } else {
                return this.getIngredient().test(object);
            }
        }
        return false;
    }

    public Either<ResourceKey<Biome>, TagKey<Biome>> getBiome() {
        return this.biome;
    }

    public Optional<BlockStateIngredient> getBypassBlock() {
        return this.bypassBlock;
    }

    public S getIngredient() {
        return this.ingredient;
    }

    @Override
    public RecipeType<? extends Recipe<R>> getType() {
        return this.type;
    }

    @Override
    public boolean matches(R container, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(R container) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return null;
    }
}
