// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/AetherRecipeSerializers.java）
package com.aetherteam.aether.recipe;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.compat.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import com.aetherteam.aether.recipe.recipes.ban.BlockBanRecipe;
import com.aetherteam.aether.recipe.recipes.ban.ItemBanRecipe;
import com.aetherteam.aether.recipe.recipes.block.*;
import com.aetherteam.aether.recipe.recipes.item.AltarRepairRecipe;
import com.aetherteam.aether.recipe.recipes.item.EnchantingRecipe;
import com.aetherteam.aether.recipe.recipes.item.FreezingRecipe;
import com.aetherteam.aether.recipe.recipes.item.IncubationRecipe;
import com.aetherteam.aether.recipe.serializer.AetherCookingSerializer;
import com.aetherteam.aether.recipe.serializer.BiomeParameterRecipeSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AetherRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, Aether.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AltarRepairRecipe>> REPAIRING = RECIPE_SERIALIZERS.register("repairing", () -> AltarRepairRecipe.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<EnchantingRecipe>> ENCHANTING = RECIPE_SERIALIZERS.register("enchanting", () -> AetherCookingSerializer.create(EnchantingRecipe::new, 250));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FreezingRecipe>> FREEZING = RECIPE_SERIALIZERS.register("freezing", () -> AetherCookingSerializer.create(FreezingRecipe::new, 800));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<IncubationRecipe>> INCUBATION = RECIPE_SERIALIZERS.register("incubation", () -> IncubationRecipe.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AmbrosiumRecipe>> AMBROSIUM_ENCHANTING = RECIPE_SERIALIZERS.register("ambrosium_enchanting", () -> new RecipeSerializer<>(AbstractBlockStateRecipe.codec(AmbrosiumRecipe::new), AbstractBlockStateRecipe.streamCodec(AmbrosiumRecipe::new)));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SwetBallRecipe>> SWET_BALL_CONVERSION = RECIPE_SERIALIZERS.register("swet_ball_conversion", () -> BiomeParameterRecipeSerializer.create(SwetBallRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<IcestoneFreezableRecipe>> ICESTONE_FREEZABLE = RECIPE_SERIALIZERS.register("icestone_freezable", () -> new RecipeSerializer<>(AbstractBlockStateRecipe.codec(IcestoneFreezableRecipe::new), AbstractBlockStateRecipe.streamCodec(IcestoneFreezableRecipe::new)));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AccessoryFreezableRecipe>> ACCESSORY_FREEZABLE = RECIPE_SERIALIZERS.register("accessory_freezable", () -> new RecipeSerializer<>(AbstractBlockStateRecipe.codec(AccessoryFreezableRecipe::new), AbstractBlockStateRecipe.streamCodec(AccessoryFreezableRecipe::new)));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PlacementConversionRecipe>> PLACEMENT_CONVERSION = RECIPE_SERIALIZERS.register("placement_conversion", () -> BiomeParameterRecipeSerializer.create(PlacementConversionRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ItemBanRecipe>> ITEM_PLACEMENT_BAN = RECIPE_SERIALIZERS.register("item_placement_ban", () -> ItemBanRecipe.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BlockBanRecipe>> BLOCK_PLACEMENT_BAN = RECIPE_SERIALIZERS.register("block_placement_ban", () -> BlockBanRecipe.SERIALIZER);
}
