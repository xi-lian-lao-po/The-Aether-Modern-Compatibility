// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：inventory/menu/AetherAccessoriesMenu.java）
package com.aetherteam.aether.inventory.menu;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.inventory.AetherAccessorySlots;
import com.aetherteam.aether.inventory.menu.slot.AccessorySlot;
import com.aetherteam.aether.mixin.mixins.common.accessor.AbstractContainerMenuAccessor;
import com.aetherteam.aether.mixin.mixins.common.accessor.CraftingMenuAccessor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 天境经典饰品界面容器菜单（底层直接对接 Curios API 的 6 类 8 格饰品槽位）。
 */
public class AetherAccessoriesMenu extends InventoryMenu {
    private static final Map<EquipmentSlot, Identifier> TEXTURE_EMPTY_SLOTS = Map.of(
        EquipmentSlot.FEET, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS,
        EquipmentSlot.LEGS, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
        EquipmentSlot.CHEST, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
        EquipmentSlot.HEAD, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET
    );
    private static final Identifier EMPTY_PENDANT_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "slot/pendant");
    private static final Identifier EMPTY_CAPE_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "slot/cape");
    private static final Identifier EMPTY_SHIELD_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "slot/shield");
    private static final Identifier EMPTY_RING_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "slot/ring");
    private static final Identifier EMPTY_GLOVES_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "slot/gloves");
    private static final Identifier EMPTY_MISC_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "slot/misc");

    private static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private final TransientCraftingContainer aetherCraftSlots = new TransientCraftingContainer(this, 2, 2);
    private final ResultContainer aetherResultSlots = new ResultContainer();
    private final Player owner;

    public final boolean hasButton;

    public AetherAccessoriesMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, true);
    }

    public AetherAccessoriesMenu(int containerId, Inventory playerInventory, boolean hasButton) {
        super(playerInventory, playerInventory.player.level().isClientSide(), playerInventory.player);
        this.owner = playerInventory.player;

        this.slots.clear();

        AbstractContainerMenuAccessor abstractContainerMenuAccessor = (AbstractContainerMenuAccessor) this;
        abstractContainerMenuAccessor.aether$setMenuType(AetherMenuTypes.ACCESSORIES.get());
        abstractContainerMenuAccessor.aether$setContainerId(containerId);
        abstractContainerMenuAccessor.aether$getRemoteSlots().clear();
        abstractContainerMenuAccessor.aether$getLastSlots().clear();

        // 槽位 0：合成结果槽
        this.addSlot(new ResultSlot(playerInventory.player, this.aetherCraftSlots, this.aetherResultSlots, 0, 154, 28));

        // 槽位 1..4：2x2 合成网格
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                this.addSlot(new Slot(this.aetherCraftSlots, j + i * 2, 116 + j * 18, 18 + i * 18));
            }
        }

        // 槽位 5..12：天境 Curios 饰品 8 格
        int x = 77;
        int y = 8;
        Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(this.owner);
        ICurioStacksHandler pendant = getStacksHandler(curiosOpt, AetherAccessorySlots.PENDANT_SLOT_ID);
        ICurioStacksHandler cape = getStacksHandler(curiosOpt, AetherAccessorySlots.CAPE_SLOT_ID);
        ICurioStacksHandler shield = getStacksHandler(curiosOpt, AetherAccessorySlots.SHIELD_SLOT_ID);
        ICurioStacksHandler ring = getStacksHandler(curiosOpt, AetherAccessorySlots.RING_SLOT_ID);
        ICurioStacksHandler gloves = getStacksHandler(curiosOpt, AetherAccessorySlots.GLOVES_SLOT_ID);
        ICurioStacksHandler accessory = getStacksHandler(curiosOpt, AetherAccessorySlots.ACCESSORY_SLOT_ID);

        this.addSlot(new AccessorySlot(this.owner, AetherAccessorySlots.PENDANT_SLOT_ID, 0, x, y, pendant, EMPTY_PENDANT_ICON));
        this.addSlot(new AccessorySlot(this.owner, AetherAccessorySlots.CAPE_SLOT_ID, 0, x, y + 18, cape, EMPTY_CAPE_ICON));
        this.addSlot(new AccessorySlot(this.owner, AetherAccessorySlots.SHIELD_SLOT_ID, 0, x, y + 36, shield, EMPTY_SHIELD_ICON));
        this.addSlot(new AccessorySlot(this.owner, AetherAccessorySlots.RING_SLOT_ID, 0, x + 18, y, ring, EMPTY_RING_ICON));
        this.addSlot(new AccessorySlot(this.owner, AetherAccessorySlots.RING_SLOT_ID, 1, x + 18, y + 18, ring, EMPTY_RING_ICON));
        this.addSlot(new AccessorySlot(this.owner, AetherAccessorySlots.GLOVES_SLOT_ID, 0, x + 18, y + 36, gloves, EMPTY_GLOVES_ICON));
        this.addSlot(new AccessorySlot(this.owner, AetherAccessorySlots.ACCESSORY_SLOT_ID, 0, x, y + 54, accessory, EMPTY_MISC_ICON));
        this.addSlot(new AccessorySlot(this.owner, AetherAccessorySlots.ACCESSORY_SLOT_ID, 1, x + 18, y + 54, accessory, EMPTY_MISC_ICON));

        this.hasButton = hasButton;

        // 槽位 13..16：盔甲 4 格
        for (int k = 0; k < 4; k++) {
            EquipmentSlot equipmentslot = SLOT_IDS[k];
            Identifier icon = TEXTURE_EMPTY_SLOTS.get(equipmentslot);
            this.addSlot(new AetherArmorSlot(playerInventory, this.owner, equipmentslot, 36 + (3 - k), 59, 8 + k * 18, icon));
        }

        // 槽位 17..43：背包 27 格
        for (int l = 0; l < 3; l++) {
            for (int j1 = 0; j1 < 9; j1++) {
                this.addSlot(new Slot(playerInventory, j1 + (l + 1) * 9, 8 + j1 * 18, 84 + l * 18));
            }
        }

        // 槽位 44..52：快捷栏 9 格
        for (int i1 = 0; i1 < 9; i1++) {
            this.addSlot(new Slot(playerInventory, i1, 8 + i1 * 18, 142));
        }

        // 槽位 53：副手格
        this.addSlot(new Slot(playerInventory, 40, 116, 62) {
            @Override
            public void setByPlayer(ItemStack newStack, ItemStack previous) {
                AetherAccessoriesMenu.this.owner.onEquipItem(EquipmentSlot.OFFHAND, previous, newStack);
                super.setByPlayer(newStack, previous);
            }

            @Override
            public @Nullable Identifier getNoItemIcon() {
                return InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
            }
        });
    }

    @Nullable
    private static ICurioStacksHandler getStacksHandler(Optional<ICuriosItemHandler> curiosOpt, String slotId) {
        return curiosOpt.flatMap(handler -> handler.getStacksHandler(slotId)).orElse(null);
    }

    @Override
    public void slotsChanged(Container inventory) {
        if (this.owner.level() instanceof ServerLevel serverLevel) {
            CraftingMenuAccessor.callSlotChangedCraftingGrid(this, serverLevel, this.owner, this.aetherCraftSlots, this.aetherResultSlots, null);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.aetherResultSlots.clearContent();
        if (!player.level().isClientSide()) {
            this.clearContainer(player, this.aetherCraftSlots);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemStack1 = slot.getItem();
            itemStack = itemStack1.copy();
            EquipmentSlot equipmentSlot = player.getEquipmentSlotForItem(itemStack);
            Map<String, ISlotType> curioSlots = CuriosApi.getItemStackSlots(itemStack, player);
            if (index == 0) {
                if (!this.moveItemStackTo(itemStack1, 17, 53, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(itemStack1, itemStack);
            } else if (index < 5) {
                if (!this.moveItemStackTo(itemStack1, 17, 53, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < 17) {
                if (!this.moveItemStackTo(itemStack1, 17, 53, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !this.slots.get(16 - equipmentSlot.getIndex()).hasItem()) {
                int i = 16 - equipmentSlot.getIndex();
                if (!this.moveItemStackTo(itemStack1, i, i + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < 53 && !curioSlots.isEmpty() && !this.getEmptyAccessorySlots(curioSlots.keySet()).isEmpty()) {
                for (int i : this.getEmptyAccessorySlots(curioSlots.keySet())) {
                    if (!this.moveItemStackTo(itemStack1, i, i + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (equipmentSlot == EquipmentSlot.OFFHAND && !this.slots.get(53).hasItem()) {
                if (!this.moveItemStackTo(itemStack1, 53, 54, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < 44) {
                if (!this.moveItemStackTo(itemStack1, 44, 53, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < 53) {
                if (!this.moveItemStackTo(itemStack1, 17, 44, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack1, 17, 53, false)) {
                return ItemStack.EMPTY;
            }
            if (itemStack1.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (itemStack1.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, itemStack1);
            if (index == 0) {
                player.drop(itemStack1, false);
            }
        }
        return itemStack;
    }

    private Set<Integer> getEmptyAccessorySlots(Set<String> slotIds) {
        Set<Integer> slots = new HashSet<>();
        for (String id : slotIds) {
            switch (id) {
                case AetherAccessorySlots.PENDANT_SLOT_ID -> slots.add(5);
                case AetherAccessorySlots.CAPE_SLOT_ID -> slots.add(6);
                case AetherAccessorySlots.SHIELD_SLOT_ID -> slots.add(7);
                case AetherAccessorySlots.RING_SLOT_ID -> slots.addAll(Set.of(8, 9));
                case AetherAccessorySlots.GLOVES_SLOT_ID -> slots.add(10);
                case AetherAccessorySlots.ACCESSORY_SLOT_ID -> slots.addAll(Set.of(11, 12));
            }
        }
        slots.removeIf(index -> this.slots.get(index).hasItem());
        return slots;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.aetherResultSlots && super.canTakeItemForPickAll(stack, slot);
    }

    /**
     * 护甲槽位（与原版包私有 ArmorSlot 保持行为一致）。
     */
    private static class AetherArmorSlot extends Slot {
        private final LivingEntity owner;
        private final EquipmentSlot slot;
        @Nullable
        private final Identifier emptyIcon;

        public AetherArmorSlot(Container inventory, LivingEntity owner, EquipmentSlot slot, int slotIndex, int x, int y, @Nullable Identifier emptyIcon) {
            super(inventory, slotIndex, x, y);
            this.owner = owner;
            this.slot = slot;
            this.emptyIcon = emptyIcon;
        }

        @Override
        public void setByPlayer(ItemStack itemStack, ItemStack previous) {
            this.owner.onEquipItem(this.slot, previous, itemStack);
            super.setByPlayer(itemStack, previous);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean mayPlace(ItemStack itemStack) {
            return itemStack.canEquip(this.slot, this.owner);
        }

        @Override
        public boolean isActive() {
            return this.owner.canUseSlot(this.slot);
        }

        @Override
        public boolean mayPickup(Player player) {
            ItemStack itemStack = this.getItem();
            return (itemStack.isEmpty() || player.isCreative() || !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE))
                && super.mayPickup(player);
        }

        @Override
        public @Nullable Identifier getNoItemIcon() {
            return this.emptyIcon;
        }
    }
}
