// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：integration/jei/categories/ban/BlockBanRecipeCategory.java）
package com.aetherteam.aether.integration.jei.categories.ban;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.recipe.recipes.ban.BlockBanRecipe;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockPropertyPair;
import com.aetherteam.aether.compat.nitrogen.recipe.BlockStateIngredient;
import com.aetherteam.aether.compat.nitrogen.recipe.input.BlockStateRecipeInput;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class BlockBanRecipeCategory extends AbstractPlacementBanRecipeCategory<BlockState, BlockStateIngredient, BlockStateRecipeInput, BlockBanRecipe> {
    public static final Identifier UID = Identifier.fromNamespaceAndPath(Aether.MODID, "block_placement_ban");
    public static final RecipeType<BlockBanRecipe> RECIPE_TYPE = RecipeType.create(Aether.MODID, "block_placement_ban", BlockBanRecipe.class);

    public BlockBanRecipeCategory(IGuiHelper guiHelper, IPlatformFluidHelper<?> fluidHelper) {
        super(guiHelper, "block_placement_ban", UID,
            guiHelper.createBlankDrawable(116, 18),
            guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(Blocks.TORCH)),
            RECIPE_TYPE, fluidHelper);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BlockBanRecipe recipe, IFocusGroup focusGroup) {
        BlockStateIngredient ingredient = recipe.getIngredient();
        BlockPropertyPair[] pairs = ingredient.getPairs();
        List<Object> ingredients = this.setupIngredients(pairs);

        int slotX = (recipe.getBypassBlock().isEmpty() || recipe.getBypassBlock().get().isEmpty()) ? 50 : 1;
        IRecipeSlotBuilder slotBuilder = builder.addSlot(RecipeIngredientRole.INPUT, slotX, 1)
            .addIngredientsUnsafe(ingredients)
            .addRichTooltipCallback((recipeSlotView, tooltip) -> this.populateAdditionalInformation(recipe, tooltip));
        this.configureBlockSlot(slotBuilder, pairs);
        super.setRecipe(builder, recipe, focusGroup);
    }
}
