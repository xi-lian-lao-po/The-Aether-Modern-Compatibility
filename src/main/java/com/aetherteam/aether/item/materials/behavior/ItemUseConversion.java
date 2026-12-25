// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/materials/behavior/ItemUseConversion.java）
package com.aetherteam.aether.item.materials.behavior;

import com.aetherteam.aether.compat.nitrogen.recipe.recipes.BlockStateRecipe;
import com.aetherteam.aether.recipe.recipes.block.MatchEventRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 物品右键方块转换配方通用接口。
 */
public interface ItemUseConversion<R extends MatchEventRecipe & BlockStateRecipe> {

    default <T extends R> InteractionResult convertBlock(RecipeType<T> recipeType, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack heldItem = context.getItemInHand();
        BlockState oldBlockState = level.getBlockState(pos);

        if (level instanceof ServerLevel serverLevel) {
            for (RecipeHolder<T> recipe : serverLevel.recipeAccess().recipeMap().byType(recipeType)) {
                if (recipe != null) {
                    BlockState newState = recipe.value().getResultState(oldBlockState);
                    if (recipe.value().matches(player, level, pos, heldItem, oldBlockState, newState, recipeType)) {
                        if (recipe.value().convert(level, pos, newState, recipe.value().getFunction())) {
                            if (player != null && !player.getAbilities().instabuild) {
                                heldItem.shrink(1);
                            }
                            return InteractionResult.SUCCESS_SERVER;
                        }
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    default <T extends R> boolean convertBlockWithoutContext(RecipeType<T> recipeType, Level level, BlockPos pos, ItemStack stack) {
        if (level instanceof ServerLevel serverLevel) {
            BlockState oldBlockState = level.getBlockState(pos);
            for (RecipeHolder<T> recipe : serverLevel.recipeAccess().recipeMap().byType(recipeType)) {
                if (recipe != null) {
                    BlockState newState = recipe.value().getResultState(oldBlockState);
                    if (recipe.value().matches(null, level, pos, null, oldBlockState, newState, recipeType)) {
                        if (recipe.value().convert(level, pos, newState, recipe.value().getFunction())) {
                            stack.shrink(1);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
