// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/serializer/PlacementBanRecipeSerializer.java）
package com.aetherteam.aether.recipe.serializer;

import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateRecipeUtil;
import com.aetherteam.aether.recipe.recipes.ban.AbstractPlacementBanRecipe;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.biome.Biome;

import java.util.Optional;
import java.util.function.Predicate;

public class PlacementBanRecipeSerializer {
    public static <T, S extends Predicate<T>, R extends RecipeInput, F extends AbstractPlacementBanRecipe<T, S, R>> void writeCommon(RegistryFriendlyByteBuf buffer, F recipe) {
        BlockStateRecipeUtil.STREAM_CODEC.encode(buffer, recipe.getBiome());
        buffer.writeOptional(recipe.getBypassBlock(), (buf, blockStateIngredient) -> BlockStateIngredient.CONTENTS_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buf, blockStateIngredient));
    }

    public interface CookieBaker<T, S extends Predicate<T>, R extends RecipeInput, F extends AbstractPlacementBanRecipe<T, S, R>> extends Function3<Either<ResourceKey<Biome>, TagKey<Biome>>, Optional<BlockStateIngredient>, S, F> {
        @Override
        F apply(Either<ResourceKey<Biome>, TagKey<Biome>> biome, Optional<BlockStateIngredient> bypassBlock, S ingredient);
    }
}
