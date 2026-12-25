// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：blockentity/AbstractAetherFurnaceBlockEntity.java）
package com.aetherteam.aether.blockentity;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.mixin.mixins.common.accessor.AbstractFurnaceBlockEntityAccessor;
import com.aetherteam.aether.recipe.recipes.item.AbstractAetherCookingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class AbstractAetherFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
    private static final int[] SLOTS_FOR_UP = new int[]{0};
    private static final int[] SLOTS_FOR_DOWN = new int[]{2, 0};
    private static final int[] SLOTS_FOR_SIDES = new int[]{1};
    protected ItemStack remainderItem = ItemStack.EMPTY;

    public AbstractAetherFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<? extends AbstractCookingRecipe> recipeType) {
        super(type, pos, state, recipeType);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractAetherFurnaceBlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        AbstractFurnaceBlockEntityAccessor accessor = (AbstractFurnaceBlockEntityAccessor) blockEntity;
        boolean wasLit = blockEntity.dataAccess.get(DATA_LIT_TIME) > 0;
        boolean changed = false;

        if (wasLit) {
            blockEntity.dataAccess.set(DATA_LIT_TIME, blockEntity.dataAccess.get(DATA_LIT_TIME) - 1);
        }

        ItemStack fuelStack = blockEntity.items.get(SLOT_FUEL);
        ItemStack inputStack = blockEntity.items.get(SLOT_INPUT);
        boolean hasInput = !inputStack.isEmpty();
        boolean hasFuel = !fuelStack.isEmpty();
        if (blockEntity.dataAccess.get(DATA_LIT_TIME) > 0 || hasFuel && hasInput) {
            RecipeHolder<? extends AbstractCookingRecipe> recipe;
            if (hasInput) {
                recipe = accessor.aether$getQuickCheck().getRecipeFor(new SingleRecipeInput(inputStack), serverLevel).orElse(null);
            } else {
                recipe = null;
            }

            int maxStackSize = blockEntity.getMaxStackSize();
            if (blockEntity.dataAccess.get(DATA_LIT_TIME) <= 0 && canAetherBurn(recipe, blockEntity.items, maxStackSize)) {
                int newLitTime = blockEntity.getBurnDuration(serverLevel.fuelValues(), fuelStack);
                blockEntity.dataAccess.set(DATA_LIT_TIME, newLitTime);
                blockEntity.dataAccess.set(DATA_LIT_DURATION, newLitTime);
                if (newLitTime > 0) {
                    changed = true;
                    ItemStackTemplate remainder = fuelStack.getCraftingRemainder();
                    fuelStack.shrink(1);
                    if (fuelStack.isEmpty()) {
                        blockEntity.items.set(SLOT_FUEL, remainder != null ? remainder.create() : ItemStack.EMPTY);
                    }
                }
            }

            if (blockEntity.dataAccess.get(DATA_LIT_TIME) > 0 && canAetherBurn(recipe, blockEntity.items, maxStackSize)) {
                int progress = blockEntity.dataAccess.get(DATA_COOKING_PROGRESS) + 1;
                blockEntity.dataAccess.set(DATA_COOKING_PROGRESS, progress);
                if (progress == blockEntity.dataAccess.get(DATA_COOKING_TOTAL_TIME)) {
                    blockEntity.dataAccess.set(DATA_COOKING_PROGRESS, 0);
                    blockEntity.dataAccess.set(DATA_COOKING_TOTAL_TIME, getAetherTotalCookTime(serverLevel, blockEntity));
                    if (blockEntity.burn(recipe, blockEntity.items, maxStackSize)) {
                        blockEntity.setRecipeUsed(recipe);
                    }
                    changed = true;
                }
            } else {
                blockEntity.dataAccess.set(DATA_COOKING_PROGRESS, 0);
            }
        } else if (blockEntity.dataAccess.get(DATA_LIT_TIME) <= 0 && blockEntity.dataAccess.get(DATA_COOKING_PROGRESS) > 0) {
            blockEntity.dataAccess.set(DATA_COOKING_PROGRESS, Mth.clamp(blockEntity.dataAccess.get(DATA_COOKING_PROGRESS) - 2, 0, blockEntity.dataAccess.get(DATA_COOKING_TOTAL_TIME)));
        }

        boolean isLit = blockEntity.dataAccess.get(DATA_LIT_TIME) > 0;
        if (wasLit != isLit) {
            changed = true;
            state = state.setValue(AbstractFurnaceBlock.LIT, isLit);
            level.setBlock(pos, state, 1 | 2);
        }

        if (changed) {
            setChanged(level, pos, state);
        }

        if (blockEntity.items.get(SLOT_INPUT).isEmpty() && blockEntity.items.get(SLOT_RESULT).isEmpty()) {
            blockEntity.remainderItem = ItemStack.EMPTY;
        }
    }

    private static ItemStack computeResult(@Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe, NonNullList<ItemStack> stacks) {
        if (recipe == null) {
            return ItemStack.EMPTY;
        }
        ItemStack inputSlotStack = stacks.get(SLOT_INPUT);
        ItemStack resultStack = recipe.value().assemble(new SingleRecipeInput(inputSlotStack));
        if (resultStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        // 保留物品修复与 SAVE_NBT_IN_RECIPE 标签的组件数据，并将修复结果耐久清零
        if (inputSlotStack.is(resultStack.getItem()) || resultStack.is(AetherTags.Items.SAVE_NBT_IN_RECIPE)) {
            resultStack = new ItemStack(resultStack.typeHolder(), 1, inputSlotStack.getComponentsPatch());
        }
        if (inputSlotStack.is(resultStack.getItem())) {
            resultStack.setDamageValue(0);
        }
        return resultStack;
    }

    private static boolean canAetherBurn(@Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe, NonNullList<ItemStack> stacks, int maxStackSize) {
        if (stacks.get(SLOT_INPUT).isEmpty() || recipe == null) {
            return false;
        }
        ItemStack resultStack = computeResult(recipe, stacks);
        if (resultStack.isEmpty()) {
            return false;
        }
        ItemStack resultSlotStack = stacks.get(SLOT_RESULT);
        if (resultSlotStack.isEmpty()) {
            return true;
        } else if (!ItemStack.isSameItemSameComponents(resultSlotStack, resultStack)) {
            return false;
        } else {
            int count = resultSlotStack.getCount() + resultStack.getCount();
            return count <= Math.min(maxStackSize, resultStack.getMaxStackSize());
        }
    }

    private static int getAetherTotalCookTime(ServerLevel level, AbstractAetherFurnaceBlockEntity blockEntity) {
        AbstractFurnaceBlockEntityAccessor accessor = (AbstractFurnaceBlockEntityAccessor) blockEntity;
        SingleRecipeInput input = new SingleRecipeInput(blockEntity.getItem(SLOT_INPUT));
        return accessor.aether$getQuickCheck().getRecipeFor(input, level).map(holder -> holder.value().cookingTime()).orElse(BURN_TIME_STANDARD);
    }

    private boolean burn(@Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe, NonNullList<ItemStack> stacks, int stackSize) {
        if (recipe != null && canAetherBurn(recipe, stacks, stackSize)) {
            ItemStack inputSlotStack = stacks.get(SLOT_INPUT);
            ItemStack resultStack = computeResult(recipe, stacks);
            ItemStack resultSlotStack = stacks.get(SLOT_RESULT);

            if (resultSlotStack.isEmpty()) {
                stacks.set(SLOT_RESULT, resultStack.copy());
            } else if (resultSlotStack.is(resultStack.getItem())) {
                resultSlotStack.grow(resultStack.getCount());
            }

            ItemStackTemplate inputRemainder = inputSlotStack.getCraftingRemainder();
            ItemStackTemplate resultRemainder = resultStack.getCraftingRemainder();
            if (inputRemainder != null && (resultRemainder == null || !inputRemainder.create().is(resultRemainder.item()))) {
                stacks.set(SLOT_INPUT, inputRemainder.create());
            } else {
                inputSlotStack.shrink(1);
            }
            return true;
        } else {
            return false;
        }
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        if (direction == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        } else {
            return direction == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
        }
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (index == SLOT_RESULT) {
            return false;
        } else if (index != SLOT_FUEL) {
            return true;
        } else {
            FuelValues fuelValues = this.level != null ? this.level.fuelValues() : null;
            return this.getBurnDuration(fuelValues, stack) > 0;
        }
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        if (this.level instanceof ServerLevel serverLevel) {
            AbstractFurnaceBlockEntityAccessor accessor = (AbstractFurnaceBlockEntityAccessor) this;
            Optional<NonNullList<Ingredient>> ingredient = accessor.aether$getQuickCheck()
                    .getRecipeFor(new SingleRecipeInput(this.items.getFirst()), serverLevel)
                    .map(recipe -> recipe.value() instanceof AbstractAetherCookingRecipe aetherRecipe ? aetherRecipe.getIngredients() : NonNullList.of(Ingredient.of(recipe.value().input().items().toList().getFirst().value())));
            if (this.remainderItem.isEmpty()) {
                ingredient.ifPresent(ing -> {
                    ItemStackTemplate remainder = stack.getCraftingRemainder();
                    this.remainderItem = remainder != null ? remainder.create() : ItemStack.EMPTY;
                });
            }
        }
        if (direction == Direction.DOWN && index == SLOT_INPUT) {
            if (!this.remainderItem.isEmpty()) {
                return stack.is(this.remainderItem.getItem());
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        super.setItem(index, stack);
        if (this.getLevel() != null) {
            this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 1 | 2);
        }
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registry) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registry);
        ContainerHelper.saveAllItems(output, this.items);
        return output.buildResult();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
