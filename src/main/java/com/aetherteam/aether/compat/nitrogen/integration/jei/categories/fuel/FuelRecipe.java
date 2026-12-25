// 内置 Nitrogen JEI 燃料条目记录
package com.aetherteam.aether.compat.nitrogen.integration.jei.categories.fuel;

import java.util.Collection;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class FuelRecipe {
    private final List<ItemStack> inputs;
    private final int burnTime;
    private final Block usage;

    public FuelRecipe(Collection<ItemStack> input, int burnTime, Block usage) {
        this.inputs = List.copyOf(input);
        this.burnTime = burnTime;
        this.usage = usage;
    }

    public List<ItemStack> getInput() {
        return this.inputs;
    }

    public int getBurnTime() {
        return this.burnTime;
    }

    public Block getUsage() {
        return this.usage;
    }
}
