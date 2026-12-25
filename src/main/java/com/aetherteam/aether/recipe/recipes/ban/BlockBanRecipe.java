// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/recipes/ban/BlockBanRecipe.java）
package com.aetherteam.aether.recipe.recipes.ban;

import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateRecipeUtil;
import com.aetherteam.aether.compat.nitrogen.recipe.input.BlockStateRecipeInput;
import com.aetherteam.aether.event.AetherEventDispatch;
import com.aetherteam.aether.recipe.AetherRecipeSerializers;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.aetherteam.aether.recipe.serializer.PlacementBanRecipeSerializer;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class BlockBanRecipe extends AbstractPlacementBanRecipe<BlockState, BlockStateIngredient, BlockStateRecipeInput> {
    public static final MapCodec<BlockBanRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            BlockStateRecipeUtil.KEY_CODEC.fieldOf("biome").forGetter(BlockBanRecipe::getBiome),
            BlockStateIngredient.CODEC.optionalFieldOf("bypass").forGetter(BlockBanRecipe::getBypassBlock),
            BlockStateIngredient.CODEC.fieldOf("ingredient").forGetter(BlockBanRecipe::getIngredient)
    ).apply(inst, BlockBanRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BlockBanRecipe> STREAM_CODEC = StreamCodec.of(
            BlockBanRecipe::toNetwork,
            BlockBanRecipe::fromNetwork
    );

    public static final RecipeSerializer<BlockBanRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    public BlockBanRecipe(Either<ResourceKey<Biome>, TagKey<Biome>> biome, Optional<BlockStateIngredient> bypassBlock, BlockStateIngredient ingredient) {
        super(AetherRecipeTypes.BLOCK_PLACEMENT_BAN.get(), biome, bypassBlock, ingredient);
    }

    public boolean banBlock(Level level, BlockPos pos, BlockState state) {
        if (this.matches(level, pos.below(), state)) {
            if (AetherEventDispatch.isBlockPlacementBanned(level, pos, state)) {
                AetherEventDispatch.onPlacementSpawnParticles(level, pos, null, null, state);
                return true;
            }
        }
        return false;
    }

    @Override
    public RecipeSerializer<? extends Recipe<BlockStateRecipeInput>> getSerializer() {
        return AetherRecipeSerializers.BLOCK_PLACEMENT_BAN.get();
    }

    private static BlockBanRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
        Either<ResourceKey<Biome>, TagKey<Biome>> biome = BlockStateRecipeUtil.STREAM_CODEC.decode(buffer);
        Optional<BlockStateIngredient> bypassBlock = buffer.readOptional((buf) -> BlockStateIngredient.CONTENTS_STREAM_CODEC.decode(buffer));
        BlockStateIngredient ingredient = BlockStateIngredient.CONTENTS_STREAM_CODEC.decode(buffer);
        return new BlockBanRecipe(biome, bypassBlock, ingredient);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buffer, BlockBanRecipe recipe) {
        PlacementBanRecipeSerializer.writeCommon(buffer, recipe);
        BlockStateIngredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.getIngredient());
    }
}
