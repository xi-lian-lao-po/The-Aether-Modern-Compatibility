// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/recipes/item/IncubationRecipe.java）
package com.aetherteam.aether.recipe.recipes.item;

import com.aetherteam.aether.recipe.AetherRecipeBookCategories;
import com.aetherteam.aether.recipe.AetherRecipeSerializers;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class IncubationRecipe implements Recipe<SingleRecipeInput> {
    public static final MapCodec<IncubationRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(IncubationRecipe::group),
            Ingredient.CODEC.fieldOf("ingredient").forGetter((recipe) -> recipe.ingredient),
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter((recipe) -> recipe.entity),
            CompoundTag.CODEC.optionalFieldOf("tag").forGetter((recipe) -> recipe.tag),
            Codec.INT.fieldOf("incubationtime").orElse(500).forGetter((recipe) -> recipe.incubationTime)
    ).apply(instance, IncubationRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, IncubationRecipe> STREAM_CODEC = StreamCodec.of(
            IncubationRecipe::toNetwork,
            IncubationRecipe::fromNetwork
    );

    public static final RecipeSerializer<IncubationRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    protected final RecipeType<IncubationRecipe> type;
    protected final String group;
    protected final Ingredient ingredient;
    protected final EntityType<?> entity;
    protected final Optional<CompoundTag> tag;
    protected final int incubationTime;

    public IncubationRecipe(String group, Ingredient ingredient, EntityType<?> entity, Optional<CompoundTag> tag, int incubationTime) {
        this.type = AetherRecipeTypes.INCUBATION.get();
        this.group = group;
        this.ingredient = ingredient;
        this.entity = entity;
        this.tag = tag;
        this.incubationTime = incubationTime;
    }

    @Override
    public boolean matches(SingleRecipeInput menu, Level level) {
        return this.ingredient.test(menu.getItem(0));
    }

    @Override
    public ItemStack assemble(SingleRecipeInput menu) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return this.group;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(this.ingredient);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return AetherRecipeBookCategories.INCUBATION_MISC.get();
    }

    public int getIncubationTime() {
        return this.incubationTime;
    }

    public EntityType<?> getEntity() {
        return this.entity;
    }

    public Optional<CompoundTag> getTag() {
        return this.tag;
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> nonNullList = NonNullList.create();
        nonNullList.add(this.ingredient);
        return nonNullList;
    }

    public Ingredient getIngredient() {
        return this.ingredient;
    }

    @Override
    public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() {
        return AetherRecipeSerializers.INCUBATION.get();
    }

    @Override
    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return this.type;
    }

    private static IncubationRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
        String group = buffer.readUtf();
        Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
        Identifier entityId = Identifier.parse(buffer.readUtf());
        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(entityId);
        Optional<CompoundTag> tag = buffer.readOptional(RegistryFriendlyByteBuf::readNbt);
        int incubationTime = buffer.readVarInt();
        return new IncubationRecipe(group, ingredient, entityType, tag, incubationTime);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buffer, IncubationRecipe recipe) {
        buffer.writeUtf(recipe.group);
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
        buffer.writeUtf(EntityType.getKey(recipe.getEntity()).toString());
        buffer.writeOptional(recipe.tag, RegistryFriendlyByteBuf::writeNbt);
        buffer.writeVarInt(recipe.getIncubationTime());
    }
}
