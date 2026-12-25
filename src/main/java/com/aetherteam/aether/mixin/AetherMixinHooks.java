// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/AetherMixinHooks.java）
package com.aetherteam.aether.mixin;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientBridge;
import com.aetherteam.aether.item.accessories.cape.CapeItem;
import com.aetherteam.aether.item.accessories.gloves.GlovesItem;
import com.aetherteam.aether.item.accessories.pendant.PendantItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.nio.file.Path;
import java.util.Optional;

public class AetherMixinHooks {
    private static final Identifier SWUFF_CAPE_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/accessory/capes/swuff_accessory.png");

    public static ItemStack isCapeVisible(LivingEntity livingEntity) {
        Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(livingEntity);
        if (curiosOpt.isPresent()) {
            Optional<ICurioStacksHandler> handlerOpt = curiosOpt.get().getStacksHandler(CapeItem.getStaticIdentifier());
            if (handlerOpt.isPresent()) {
                ICurioStacksHandler handler = handlerOpt.get();
                if (handler.getSlots() > 0 && handler.getRenders().size() > 0 && handler.getRenders().get(0)) {
                    ItemStack cosmeticStack = handler.getCosmeticStacks().getSlots() > 0 ? handler.getCosmeticStacks().getStackInSlot(0) : ItemStack.EMPTY;
                    if (!cosmeticStack.isEmpty()) {
                        return cosmeticStack;
                    }
                    ItemStack stack = handler.getStacks().getStackInSlot(0);
                    if (!stack.isEmpty()) {
                        return stack;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static Identifier getCapeTexture(ItemStack stack) {
        if (stack.getItem() instanceof CapeItem capeItem) {
            if (stack.getHoverName().getString().equalsIgnoreCase("swuff_'s cape")) {
                return SWUFF_CAPE_LOCATION;
            } else {
                return capeItem.getCapeTexture();
            }
        }
        return null;
    }

    public static boolean canUnlockLevel(Path basePath) {
        return AetherClientBridge.canUnlockLevel(basePath);
    }

    public static boolean canReplaceCurrentAccessory(Mob mob, ItemStack candidate, ItemStack existing) {
        if (EnchantmentHelper.hasAnyEnchantments(existing)) {
            return false;
        } else {
            if (candidate.getItem() instanceof GlovesItem candidateGloves) {
                if (!(existing.getItem() instanceof GlovesItem existingGloves)) {
                    return true;
                } else {
                    if (candidateGloves.getDamage() != existingGloves.getDamage()) {
                        return candidateGloves.getDamage() > existingGloves.getDamage();
                    } else {
                        return mob.canReplaceEqualItem(candidate, existing);
                    }
                }
            } else if (candidate.getItem() instanceof PendantItem) {
                if (!(existing.getItem() instanceof PendantItem)) {
                    return true;
                } else {
                    return mob.canReplaceEqualItem(candidate, existing);
                }
            }
        }
        return false;
    }

    public static String getIdentifierForItem(LivingEntity livingEntity, ItemStack stack) {
        if (stack.getItem() instanceof GlovesItem glovesItem) {
            return glovesItem.getIdentifier();
        } else if (stack.getItem() instanceof PendantItem pendantItem && (livingEntity.getType() == EntityType.PIGLIN || livingEntity.getType() == EntityType.ZOMBIFIED_PIGLIN)) {
            return pendantItem.getIdentifier();
        }
        return null;
    }

    public static ItemStack getItemByIdentifier(LivingEntity livingEntity, String identifier) {
        Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(livingEntity);
        if (curiosOpt.isPresent()) {
            Optional<ICurioStacksHandler> handlerOpt = curiosOpt.get().getStacksHandler(identifier);
            if (handlerOpt.isPresent() && handlerOpt.get().getStacks().getSlots() > 0) {
                return handlerOpt.get().getStacks().getStackInSlot(0);
            }
        }
        return ItemStack.EMPTY;
    }

    public static void setItemByIdentifier(LivingEntity livingEntity, ItemStack itemStack, String identifier) {
        Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(livingEntity);
        if (curiosOpt.isPresent()) {
            Optional<ICurioStacksHandler> handlerOpt = curiosOpt.get().getStacksHandler(identifier);
            if (handlerOpt.isPresent() && handlerOpt.get().getStacks().getSlots() > 0) {
                handlerOpt.get().getStacks().setStackInSlot(0, itemStack);
            }
        }
    }
}
