// 内置 Nitrogen JEI 抽象燃料配方分类基类
package com.aetherteam.aether.compat.nitrogen.integration.jei.categories.fuel;

import com.aetherteam.aether.compat.nitrogen.integration.jei.categories.AbstractRecipeCategory;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.text.NumberFormat;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractFuelCategory extends AbstractRecipeCategory<FuelRecipe> {
    protected final LoadingCache<Integer, IDrawableAnimated> cachedFuelIndicator;
    protected final IDrawableStatic fuelBackground;

    public AbstractFuelCategory(IGuiHelper helper, String id, Identifier uid, IDrawable icon, IRecipeType<FuelRecipe> recipeType, List<String> fuelIndicators) {
        super(id, uid, helper.createBlankDrawable(140, 34), icon, recipeType);
        this.fuelBackground = helper.getSlotDrawable();
        this.cachedFuelIndicator = CacheBuilder.newBuilder()
                .maximumSize(25)
                .build(new CacheLoader<>() {
                    @Override
                    public IDrawableAnimated load(Integer burnTime) {
                        return helper.drawableBuilder(AbstractFuelCategory.this.getTexture(), 0, 0, 14, 14)
                                .setTextureSize(14, 14)
                                .buildAnimated(burnTime, IDrawableAnimated.StartDirection.TOP, true);
                    }
                });
    }

    public abstract Identifier getTexture();

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FuelRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 17).addItemStacks(recipe.getInput());
    }

    @Override
    public void draw(FuelRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        this.fuelBackground.draw(guiGraphics, 0, 16);
        int burnTime = recipe.getBurnTime();
        IDrawableAnimated flame = this.cachedFuelIndicator.getUnchecked(burnTime);
        flame.draw(guiGraphics, 1, 0);
        Component smeltCountText = this.createSmeltCountText(burnTime, recipe.getUsage().getName());
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        guiGraphics.text(font, smeltCountText, 24, 13, 0xFF808080, false);
    }

    protected Component createSmeltCountText(int burnTime, Component blockName) {
        if (burnTime == 200) {
            return Component.translatable("gui.jei.category.fuel.smeltCount.single");
        }
        NumberFormat numberInstance = NumberFormat.getNumberInstance();
        numberInstance.setMaximumFractionDigits(2);
        String smeltCount = numberInstance.format(burnTime / 200.0F);
        return Component.translatable("gui.jei.category.fuel.smeltCount", smeltCount);
    }
}
