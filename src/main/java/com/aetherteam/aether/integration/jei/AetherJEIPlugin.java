// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：integration/jei/AetherJEIPlugin.java）
package com.aetherteam.aether.integration.jei;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.integration.jei.categories.ban.BlockBanRecipeCategory;
import com.aetherteam.aether.integration.jei.categories.ban.ItemBanRecipeCategory;
import com.aetherteam.aether.integration.jei.categories.block.*;
import com.aetherteam.aether.integration.jei.categories.fuel.AetherFuelCategory;
import com.aetherteam.aether.integration.jei.categories.fuel.AetherFuelRecipeMaker;
import com.aetherteam.aether.integration.jei.categories.item.AltarRepairRecipeCategory;
import com.aetherteam.aether.integration.jei.categories.item.EnchantingRecipeCategory;
import com.aetherteam.aether.integration.jei.categories.item.FreezingRecipeCategory;
import com.aetherteam.aether.integration.jei.categories.item.IncubationRecipeCategory;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.aetherteam.aether.recipe.recipes.item.AbstractAetherCookingRecipe;
import com.aetherteam.aether.recipe.recipes.item.AltarRepairRecipe;
import com.aetherteam.aether.recipe.recipes.item.EnchantingRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class AetherJEIPlugin implements IModPlugin {
    // 26.1.2 客户端通过 RecipesReceivedEvent 同步的配方缓存
    private static RecipeMap clientRecipes = RecipeMap.EMPTY;

    public static void setClientRecipes(RecipeMap recipeMap) {
        clientRecipes = recipeMap;
    }

    public static void clearClientRecipes() {
        clientRecipes = RecipeMap.EMPTY;
    }

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(Aether.MODID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new EnchantingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AltarRepairRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new FreezingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new IncubationRecipeCategory(registration.getJeiHelpers().getGuiHelper()));

        registration.addRecipeCategories(new AetherFuelCategory(registration.getJeiHelpers().getGuiHelper()));

        registration.addRecipeCategories(new AmbrosiumRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new SwetBallRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new IcestoneFreezableRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new AccessoryFreezableRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new PlacementConversionRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new ItemBanRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
        registration.addRecipeCategories(new BlockBanRecipeCategory(registration.getJeiHelpers().getGuiHelper(), registration.getJeiHelpers().getPlatformFluidHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeMap recipes = clientRecipes;

        List<EnchantingRecipe> enchantingRecipes = new ArrayList<>();
        List<AltarRepairRecipe> repairRecipes = new ArrayList<>();
        for (RecipeHolder<? extends AbstractAetherCookingRecipe> holder : recipes.byType(AetherRecipeTypes.ENCHANTING.get())) {
            if (holder.value() instanceof EnchantingRecipe enchanting) {
                enchantingRecipes.add(enchanting);
            } else if (holder.value() instanceof AltarRepairRecipe repair) {
                repairRecipes.add(repair);
            }
        }
        registration.addRecipes(EnchantingRecipeCategory.RECIPE_TYPE, enchantingRecipes);
        registration.addRecipes(AltarRepairRecipeCategory.RECIPE_TYPE, repairRecipes);
        registration.addRecipes(FreezingRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.FREEZING.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(IncubationRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.INCUBATION.get()).stream().map(RecipeHolder::value).toList());

        registration.addRecipes(AetherFuelCategory.RECIPE_TYPE, AetherFuelRecipeMaker.getFuelRecipes());

        registration.addRecipes(AmbrosiumRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.AMBROSIUM_ENCHANTING.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(SwetBallRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.SWET_BALL_CONVERSION.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(IcestoneFreezableRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.ICESTONE_FREEZABLE.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(AccessoryFreezableRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.ACCESSORY_FREEZABLE.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(PlacementConversionRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.PLACEMENT_CONVERSION.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(ItemBanRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.ITEM_PLACEMENT_BAN.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(BlockBanRecipeCategory.RECIPE_TYPE, recipes.byType(AetherRecipeTypes.BLOCK_PLACEMENT_BAN.get()).stream().map(RecipeHolder::value).toList());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {

        registration.addRecipeCatalyst(new ItemStack(AetherBlocks.ALTAR.get()), EnchantingRecipeCategory.RECIPE_TYPE, AltarRepairRecipeCategory.RECIPE_TYPE, AetherFuelCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherBlocks.FREEZER.get()), FreezingRecipeCategory.RECIPE_TYPE, AetherFuelCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherBlocks.INCUBATOR.get()), IncubationRecipeCategory.RECIPE_TYPE, AetherFuelCategory.RECIPE_TYPE);

        registration.addRecipeCatalyst(new ItemStack(AetherItems.AMBROSIUM_SHARD.get()), AmbrosiumRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherItems.SWET_BALL.get()), SwetBallRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherBlocks.ICESTONE.get()), IcestoneFreezableRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherBlocks.ICESTONE_SLAB.get()), IcestoneFreezableRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherBlocks.ICESTONE_STAIRS.get()), IcestoneFreezableRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherBlocks.ICESTONE_WALL.get()), IcestoneFreezableRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherItems.ICE_RING.get()), AccessoryFreezableRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherItems.ICE_PENDANT.get()), AccessoryFreezableRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(AetherItems.AETHER_PORTAL_FRAME.get()), PlacementConversionRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.FLINT_AND_STEEL), ItemBanRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(Blocks.TORCH), BlockBanRecipeCategory.RECIPE_TYPE);
    }
}
