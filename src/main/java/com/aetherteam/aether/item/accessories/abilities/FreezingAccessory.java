// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/abilities/FreezingAccessory.java）
package com.aetherteam.aether.item.accessories.abilities;

import com.aetherteam.aether.block.FreezingBehavior;
import com.aetherteam.aether.event.AetherEventDispatch;
import com.aetherteam.aether.event.FreezeEvent;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.aetherteam.aether.recipe.recipes.block.AccessoryFreezableRecipe;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

import java.util.Optional;

/**
 * 寒冰饰品冻结周围方块逻辑（寒冰戒指、寒冰吊坠）。
 */
public interface FreezingAccessory extends FreezingBehavior<ItemStack> {

    default void freezeTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity livingEntity = slotContext.entity();
        if (!(livingEntity instanceof Player player) || (!player.getAbilities().flying && !player.isSpectator())) {
            int damage = this.freezeBlocks(livingEntity.level(), livingEntity.blockPosition(), stack, 1.9F);
            if (livingEntity.level() instanceof ServerLevel serverLevel) {
                stack.hurtAndBreak(damage / 3, serverLevel, livingEntity, item -> CuriosApi.broadcastCurioBreakEvent(slotContext));
            }
        }
    }

    @Override
    default int freezeFromRecipe(Level level, BlockPos pos, BlockPos origin, ItemStack source, int flag) {
        if (level instanceof ServerLevel serverLevel) {
            BlockState oldBlockState = level.getBlockState(pos);
            FluidState fluidState = level.getFluidState(pos);
            for (RecipeHolder<AccessoryFreezableRecipe> recipe : serverLevel.recipeAccess().recipeMap().byType(AetherRecipeTypes.ACCESSORY_FREEZABLE.get())) {
                AccessoryFreezableRecipe freezableRecipe = recipe.value();
                if (fluidState.isEmpty() || oldBlockState.is(fluidState.createLegacyBlock().getBlock())) {
                    if (freezableRecipe.matches(level, pos, oldBlockState)) {
                        BlockState newBlockState = freezableRecipe.getResultState(oldBlockState);
                        Optional<CacheableFunction> function = freezableRecipe.getFunction();
                        return this.freezeBlockAt(level, pos, origin, oldBlockState, newBlockState, function, source, flag);
                    }
                } else if (!oldBlockState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                    oldBlockState = fluidState.createLegacyBlock();
                    if (freezableRecipe.matches(level, pos, oldBlockState)) {
                        level.destroyBlock(pos, true);
                        BlockState newBlockState = freezableRecipe.getResultState(oldBlockState);
                        Optional<CacheableFunction> function = freezableRecipe.getFunction();
                        return this.freezeBlockAt(level, pos, origin, oldBlockState, newBlockState, function, source, flag);
                    }
                }
            }
        }
        return 0;
    }

    @Override
    default FreezeEvent onFreeze(LevelAccessor level, BlockPos pos, BlockPos origin, BlockState oldBlockState, BlockState newBlockState, ItemStack source) {
        return AetherEventDispatch.onItemFreezeFluid(level, pos, oldBlockState, newBlockState, source);
    }
}
