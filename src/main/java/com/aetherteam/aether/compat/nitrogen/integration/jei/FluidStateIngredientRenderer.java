// 内置 Nitrogen JEI 流体状态原料渲染器（仅依赖公共 JEI API）
package com.aetherteam.aether.compat.nitrogen.integration.jei;

import com.aetherteam.aether.compat.nitrogen.client.renderer.state.FluidStateRenderState;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public record FluidStateIngredientRenderer<T>(IPlatformFluidHelper<T> fluidHelper) implements IIngredientRenderer<T> {
    @Override
    public void render(GuiGraphicsExtractor graphics, @Nullable T ingredient) {
        if (ingredient != null) {
            IIngredientTypeWithSubtypes<Fluid, T> type = this.fluidHelper.getFluidIngredientType();
            Fluid fluidType = type.getBase(ingredient);
            FluidState fluidState = fluidType.defaultFluidState();
            int x = (int) graphics.pose().m20();
            int y = (int) graphics.pose().m21();
            graphics.submitPictureInPictureRenderState(new FluidStateRenderState(fluidState, x, y, x + 16, y + 16, graphics.peekScissorStack()));
        }
    }

    @Override
    public List<Component> getTooltip(T ingredient, TooltipFlag tooltipFlag) {
        List<Component> components = new ArrayList<>();
        if (ingredient instanceof FluidStack fluidStack) {
            Fluid fluid = fluidStack.getFluid();
            if (fluid.isSame(Fluids.EMPTY)) {
                return List.of();
            }
            components.add(fluidStack.getHoverName());
            if (tooltipFlag.isAdvanced()) {
                Identifier id = BuiltInRegistries.FLUID.getKey(fluid);
                if (id != null && !id.equals(BuiltInRegistries.FLUID.getDefaultKey())) {
                    components.add(Component.literal(id.toString()).withStyle(ChatFormatting.DARK_GRAY));
                }
            }
        }
        return components;
    }
}
