// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/recipes/ban/ItemBanRecipe.java）
package com.aetherteam.aether.recipe.recipes.ban;

import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateRecipeUtil;
import com.aetherteam.aether.event.AetherEventDispatch;
import com.aetherteam.aether.recipe.AetherRecipeSerializers;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.aetherteam.aether.recipe.serializer.PlacementBanRecipeSerializer;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.Optional;

public class ItemBanRecipe extends AbstractPlacementBanRecipe<ItemStack, Ingredient, SingleRecipeInput> {
    public static final MapCodec<ItemBanRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            BlockStateRecipeUtil.KEY_CODEC.fieldOf("biome").forGetter(ItemBanRecipe::getBiome),
            BlockStateIngredient.CODEC.optionalFieldOf("bypass").forGetter(ItemBanRecipe::getBypassBlock),
            Ingredient.CODEC.fieldOf("ingredient").forGetter(ItemBanRecipe::getIngredient)
    ).apply(inst, ItemBanRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemBanRecipe> STREAM_CODEC = StreamCodec.of(
            ItemBanRecipe::toNetwork,
            ItemBanRecipe::fromNetwork
    );

    public static final RecipeSerializer<ItemBanRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    public ItemBanRecipe(Either<ResourceKey<Biome>, TagKey<Biome>> biome, Optional<BlockStateIngredient> bypassBlock, Ingredient ingredient) {
        super(AetherRecipeTypes.ITEM_PLACEMENT_BAN.get(), biome, bypassBlock, ingredient);
    }

    public boolean banItem(Level level, BlockPos pos, Direction direction, ItemStack stack, boolean spawnParticles) {
        if (this.matches(level, pos, stack)) {
            if (AetherEventDispatch.isItemPlacementBanned(level, pos, stack)) {
                if (spawnParticles) {
                    AetherEventDispatch.onPlacementSpawnParticles(level, pos, direction, stack, null);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() {
        return AetherRecipeSerializers.ITEM_PLACEMENT_BAN.get();
    }

    private static ItemBanRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
        Either<ResourceKey<Biome>, TagKey<Biome>> biome = BlockStateRecipeUtil.STREAM_CODEC.decode(buffer);
        Optional<BlockStateIngredient> bypassBlock = buffer.readOptional((buf) -> BlockStateIngredient.CONTENTS_STREAM_CODEC.decode(buffer));
        Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
        return new ItemBanRecipe(biome, bypassBlock, ingredient);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buffer, ItemBanRecipe recipe) {
        PlacementBanRecipeSerializer.writeCommon(buffer, recipe);
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.getIngredient());
    }
}
