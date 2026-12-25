// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/serializer/BiomeParameterRecipeSerializer.java）
package com.aetherteam.aether.recipe.serializer;

import com.aetherteam.aether.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateRecipeUtil;
import com.aetherteam.aether.recipe.recipes.block.AbstractBiomeParameterRecipe;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.biome.Biome;

import java.util.Optional;

public class BiomeParameterRecipeSerializer {
    public static <T extends AbstractBiomeParameterRecipe> RecipeSerializer<T> create(Factory<T> factory) {
        return new RecipeSerializer<>(codec(factory), streamCodec(factory));
    }

    public static <T extends AbstractBiomeParameterRecipe> MapCodec<T> codec(Factory<T> factory) {
        return RecordCodecBuilder.mapCodec(inst -> inst.group(
                BlockStateRecipeUtil.KEY_CODEC.optionalFieldOf("biome").forGetter(AbstractBiomeParameterRecipe::getBiome),
                BlockStateIngredient.CODEC.fieldOf("ingredient").forGetter(AbstractBiomeParameterRecipe::getIngredient),
                BlockPropertyPair.CODEC.fieldOf("result").forGetter(AbstractBiomeParameterRecipe::getResult),
                Identifier.CODEC.optionalFieldOf("mcfunction").forGetter(AbstractBiomeParameterRecipe::getFunctionId)
        ).apply(inst, factory::create));
    }

    public static <T extends AbstractBiomeParameterRecipe> StreamCodec<RegistryFriendlyByteBuf, T> streamCodec(Factory<T> factory) {
        return StreamCodec.of(
                (buffer, recipe) -> toNetwork(buffer, recipe),
                (buffer) -> fromNetwork(buffer, factory)
        );
    }

    public static <T extends AbstractBiomeParameterRecipe> T fromNetwork(RegistryFriendlyByteBuf buffer, Factory<T> factory) {
        Optional<Either<ResourceKey<Biome>, TagKey<Biome>>> biome = buffer.readOptional((buf) -> BlockStateRecipeUtil.STREAM_CODEC.decode((RegistryFriendlyByteBuf) buf));
        BlockStateIngredient ingredient = BlockStateIngredient.CONTENTS_STREAM_CODEC.decode(buffer);
        BlockPropertyPair result = BlockStateRecipeUtil.readPair(buffer);
        Optional<Identifier> function = buffer.readOptional(Identifier.STREAM_CODEC::decode);
        return factory.create(biome, ingredient, result, function);
    }

    public static <T extends AbstractBiomeParameterRecipe> void toNetwork(RegistryFriendlyByteBuf buffer, T recipe) {
        buffer.writeOptional(recipe.getBiome(), (buf, either) -> BlockStateRecipeUtil.STREAM_CODEC.encode((RegistryFriendlyByteBuf) buf, either));
        BlockStateIngredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.getIngredient());
        BlockStateRecipeUtil.writePair(buffer, recipe.getResult());
        buffer.writeOptional(recipe.getFunctionId(), Identifier.STREAM_CODEC::encode);
    }

    public interface Factory<T extends AbstractBiomeParameterRecipe> {
        T create(Optional<Either<ResourceKey<Biome>, TagKey<Biome>>> biome, BlockStateIngredient ingredient, BlockPropertyPair result, Optional<Identifier> function);
    }
}
