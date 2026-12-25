// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：recipe/recipes/item/AltarRepairRecipe.java）
package com.aetherteam.aether.recipe.recipes.item;

import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.recipe.AetherBookCategory;
import com.aetherteam.aether.recipe.AetherRecipeSerializers;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

public class AltarRepairRecipe extends AbstractAetherCookingRecipe {
    public static final MapCodec<AltarRepairRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(AbstractCookingRecipe::group),
            Ingredient.CODEC.fieldOf("ingredient").forGetter((recipe) -> recipe.ingredient),
            Codec.INT.fieldOf("repairTime").orElse(500).forGetter(AbstractCookingRecipe::cookingTime)
    ).apply(instance, AltarRepairRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AltarRepairRecipe> STREAM_CODEC = StreamCodec.of(
            AltarRepairRecipe::toNetwork,
            AltarRepairRecipe::fromNetwork
    );

    public static final RecipeSerializer<AltarRepairRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    public final Ingredient ingredient;

    public AltarRepairRecipe(String group, Ingredient ingredient, int repairTime) {
        super(group, AetherBookCategory.ENCHANTING_REPAIR, ingredient, resolveDisplayTemplate(ingredient), 0.0F, repairTime);
        this.ingredient = ingredient;
    }

    private static ItemStackTemplate resolveDisplayTemplate(Ingredient ingredient) {
        try {
            return ingredient.items().findFirst().map(ItemStackTemplate::new).orElseGet(() -> new ItemStackTemplate(Items.BARRIER));
        } catch (Exception ignored) {
            // 数据包加载阶段标签可能尚未绑定，使用模板占位避免过早构造 ItemStack
            return new ItemStackTemplate(Items.BARRIER);
        }
    }

    @Override
    public ItemStack getResult() {
        return this.ingredient.items().findFirst().map(ItemStack::new).orElseGet(super::getResult);
    }

    @Override
    public ItemStack assemble(SingleRecipeInput inventory) {
        if (!inventory.item().isEmpty()) {
            return new ItemStack(inventory.item().typeHolder(), 1);
        }
        return this.ingredient.items().findFirst().map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    @Override
    protected Item furnaceIcon() {
        return AetherBlocks.ALTAR.get().asItem();
    }

    @Override
    public RecipeSerializer<? extends AbstractCookingRecipe> getSerializer() {
        return AetherRecipeSerializers.REPAIRING.get();
    }

    @Override
    public RecipeType<? extends AbstractCookingRecipe> getType() {
        return AetherRecipeTypes.ENCHANTING.get();
    }

    private static AltarRepairRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
        String group = buffer.readUtf();
        Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
        int cookingTime = buffer.readVarInt();
        return new AltarRepairRecipe(group, ingredient, cookingTime);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buffer, AltarRepairRecipe recipe) {
        buffer.writeUtf(recipe.group());
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
        buffer.writeVarInt(recipe.cookingTime());
    }
}
