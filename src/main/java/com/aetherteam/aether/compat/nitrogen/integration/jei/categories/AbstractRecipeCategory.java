// 内置 Nitrogen JEI 抽象配方分类基类
package com.aetherteam.aether.compat.nitrogen.integration.jei.categories;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public abstract class AbstractRecipeCategory<T> extends mezz.jei.api.recipe.category.AbstractRecipeCategory<T> {
    protected final String id;
    protected final Identifier uid;
    protected final IDrawable background;

    public AbstractRecipeCategory(String id, Identifier uid, IDrawable background, IDrawable icon, IRecipeType<T> recipeType) {
        super(recipeType, Component.translatable("gui." + uid.getNamespace() + ".jei." + id), icon, background.getWidth(), background.getHeight());
        this.id = id;
        this.uid = uid;
        this.background = background;
    }

    @Override
    public void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        this.background.draw(guiGraphics);
    }

    public Identifier getUid() {
        return this.uid;
    }
}
