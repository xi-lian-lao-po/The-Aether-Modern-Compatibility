// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：integration/jei/categories/fuel/AetherFuelCategory.java）
package com.aetherteam.aether.integration.jei.categories.fuel;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.compat.nitrogen.integration.jei.categories.fuel.AbstractFuelCategory;
import com.aetherteam.aether.compat.nitrogen.integration.jei.categories.fuel.FuelRecipe;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.resources.Identifier;

import java.util.List;

public class AetherFuelCategory extends AbstractFuelCategory {
    public static final Identifier UID = Identifier.fromNamespaceAndPath(Aether.MODID, "fuel");
    public static final Identifier ICON_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/sprites/menu/lit_progress_transparent.png");
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/menu/altar.png");
    public static final RecipeType<FuelRecipe> RECIPE_TYPE = RecipeType.create(Aether.MODID, "fuel", FuelRecipe.class);

    public AetherFuelCategory(IGuiHelper helper) {
        super(helper, "fuel", UID,
            helper.drawableBuilder(ICON_TEXTURE, 0, 0, 14, 14).setTextureSize(14, 14).build(),
            RECIPE_TYPE,
            List.of(AetherBlocks.ALTAR.get().getName().getString(), AetherBlocks.FREEZER.get().getName().getString(), AetherBlocks.INCUBATOR.get().getName().getString()));
    }

    @Override
    public Identifier getTexture() {
        return ICON_TEXTURE;
    }
}
