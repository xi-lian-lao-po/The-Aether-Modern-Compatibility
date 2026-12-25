// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，新增 Curios 饰品槽位包装类）
package com.aetherteam.aether.inventory.menu.slot;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import javax.annotation.Nullable;

/**
 * 包装 Curios 饰品槽位的容器槽位，供天境经典饰品界面菜单使用。
 */
public class AccessorySlot extends Slot {
    private static final Container EMPTY_CONTAINER = new SimpleContainer(1);

    private final LivingEntity owner;
    private final String identifier;
    private final int curioIndex;
    @Nullable
    private final ICurioStacksHandler stacksHandler;
    @Nullable
    private final IDynamicStackHandler stackHandler;
    @Nullable
    private final Identifier emptyIcon;

    public AccessorySlot(
        LivingEntity owner,
        String identifier,
        int curioIndex,
        int x,
        int y,
        @Nullable ICurioStacksHandler stacksHandler,
        @Nullable Identifier emptyIcon
    ) {
        super(EMPTY_CONTAINER, 0, x, y);
        this.owner = owner;
        this.identifier = identifier;
        this.curioIndex = curioIndex;
        this.stacksHandler = stacksHandler;
        this.stackHandler = stacksHandler != null ? stacksHandler.getStacks() : null;
        this.emptyIcon = emptyIcon;
    }

    private SlotContext createSlotContext() {
        boolean visible = this.isRenderEnabled();
        return new SlotContext(this.identifier, this.owner, this.curioIndex, false, visible);
    }

    public String getSlotIdentifier() {
        return this.identifier;
    }

    public int getCurioIndex() {
        return this.curioIndex;
    }

    public boolean isRenderEnabled() {
        if (this.stacksHandler != null) {
            NonNullList<Boolean> renders = this.stacksHandler.getRenders();
            if (this.curioIndex >= 0 && this.curioIndex < renders.size()) {
                return renders.get(this.curioIndex);
            }
        }
        return true;
    }

    public void setRenderEnabled(boolean enabled) {
        if (this.stacksHandler != null) {
            NonNullList<Boolean> renders = this.stacksHandler.getRenders();
            if (this.curioIndex >= 0 && this.curioIndex < renders.size()) {
                renders.set(this.curioIndex, enabled);
            }
        }
    }

    public boolean toggleRender() {
        boolean next = !this.isRenderEnabled();
        this.setRenderEnabled(next);
        return next;
    }

    public boolean isAvailable() {
        return this.stackHandler != null && this.curioIndex >= 0 && this.curioIndex < this.stackHandler.getSlots();
    }

    @Override
    public boolean isActive() {
        return this.isAvailable();
    }

    @Override
    public ItemStack getItem() {
        if (!this.isAvailable()) {
            return ItemStack.EMPTY;
        }
        return this.stackHandler.getStackInSlot(this.curioIndex);
    }

    @Override
    public void set(ItemStack stack) {
        if (this.isAvailable()) {
            this.stackHandler.setStackInSlot(this.curioIndex, stack);
            this.setChanged();
        }
    }

    @Override
    public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
        if (this.isAvailable()) {
            this.stackHandler.setStackInSlot(this.curioIndex, newStack);
            this.setChanged();
        }
    }

    @Override
    public void setChanged() {
        if (this.stacksHandler != null) {
            this.stacksHandler.update();
        }
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (!this.isAvailable() || stack.isEmpty()) {
            return false;
        }
        SlotContext ctx = this.createSlotContext();
        if (!CuriosApi.isStackValid(ctx, stack)) {
            return false;
        }
        ICurio curio = CuriosApi.getCurioOrNull(stack);
        return curio == null || curio.canEquip(ctx);
    }

    @Override
    public boolean mayPickup(Player player) {
        if (!this.isAvailable()) {
            return false;
        }
        ItemStack stack = this.getItem();
        if (stack.isEmpty()) {
            return true;
        }
        ICurio curio = CuriosApi.getCurioOrNull(stack);
        return curio == null || curio.canUnequip(this.createSlotContext());
    }

    @Override
    public ItemStack remove(int amount) {
        if (!this.isAvailable()) {
            return ItemStack.EMPTY;
        }
        return this.stackHandler.extractItem(this.curioIndex, amount, false);
    }

    @Override
    public boolean isSameInventory(Slot other) {
        return other instanceof AccessorySlot accessorySlot
            && this.stackHandler != null
            && this.stackHandler == accessorySlot.stackHandler;
    }

    @Override
    public @Nullable Identifier getNoItemIcon() {
        return this.emptyIcon;
    }
}
