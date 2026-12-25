// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/EquipmentUtil.java）
package com.aetherteam.aether.item;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.item.accessories.cape.CapeItem;
import com.aetherteam.aether.item.accessories.gloves.GlovesItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * 装备与 Curios 饰品查询工具类。
 */
public final class EquipmentUtil {

    public static boolean isFullStrength(LivingEntity attacker) {
        boolean combatifyLoaded = ModList.get().isLoaded("combatify");
        return !(attacker instanceof Player player) || (combatifyLoaded ? player.getAttackStrengthScale(1.0F) >= 1.95F : player.getAttackStrengthScale(1.0F) >= 1.0F);
    }

    public static double calculateZaniteBuff(ItemStack stack, double baseValue) {
        return baseValue * (2.0 * ((double) stack.getDamageValue()) / ((double) stack.getMaxDamage()) + 0.5);
    }

    @Nullable
    public static SlotResult getGloves(LivingEntity entity) {
        return findFirstAccessory(entity, stack -> stack.getItem() instanceof GlovesItem).orElse(null);
    }

    public static List<SlotResult> getZaniteRings(LivingEntity entity) {
        return getAccessories(entity, AetherItems.ZANITE_RING.get());
    }

    @Nullable
    public static SlotResult getZanitePendant(LivingEntity entity) {
        return getAccessory(entity, AetherItems.ZANITE_PENDANT.get());
    }

    public static boolean hasFreezingAccessory(LivingEntity entity) {
        return hasAccessory(entity, AetherItems.ICE_PENDANT.get()) || hasAccessory(entity, AetherItems.ICE_RING.get());
    }

    public static boolean hasSwetPacifyingAccessory(LivingEntity entity) {
        return findFirstAccessory(entity, stack -> stack.is(AetherTags.Items.PACIFIES_SWETS)).isPresent();
    }

    public static boolean hasSwetCape(LivingEntity entity) {
        return hasAccessory(entity, AetherItems.SWET_CAPE.get());
    }

    public static boolean hasInvisibilityCloak(LivingEntity entity) {
        return hasAccessory(entity, AetherItems.INVISIBILITY_CLOAK.get());
    }

    public static boolean hasCape(LivingEntity entity) {
        return findFirstAccessory(entity, stack -> stack.getItem() instanceof CapeItem).isPresent();
    }

    @Nullable
    public static SlotResult getCape(LivingEntity entity) {
        return findFirstAccessory(entity, stack -> stack.getItem() instanceof CapeItem).orElse(null);
    }

    public static boolean hasAccessory(LivingEntity entity, Item item) {
        return findFirstAccessory(entity, item).isPresent();
    }

    @Nullable
    public static SlotResult getAccessory(LivingEntity entity, Item item) {
        return findFirstAccessory(entity, item).orElse(null);
    }

    public static List<SlotResult> getAccessories(LivingEntity entity, Item item) {
        Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(entity);
        return curiosOpt.map(handler -> handler.findCurios(item)).orElse(List.of());
    }

    public static boolean hasSentryBoots(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.FEET).is(AetherItems.SENTRY_BOOTS.get());
    }

    public static boolean hasFullGravititeSet(LivingEntity entity) {
        return hasArmorSet(entity, AetherItems.GRAVITITE_HELMET.get(), AetherItems.GRAVITITE_CHESTPLATE.get(), AetherItems.GRAVITITE_LEGGINGS.get(), AetherItems.GRAVITITE_BOOTS.get(), AetherItems.GRAVITITE_GLOVES.get());
    }

    public static boolean hasFullValkyrieSet(LivingEntity entity) {
        return hasArmorSet(entity, AetherItems.VALKYRIE_HELMET.get(), AetherItems.VALKYRIE_CHESTPLATE.get(), AetherItems.VALKYRIE_LEGGINGS.get(), AetherItems.VALKYRIE_BOOTS.get(), AetherItems.VALKYRIE_GLOVES.get());
    }

    public static boolean hasFullNeptuneSet(LivingEntity entity) {
        return hasArmorSet(entity, AetherItems.NEPTUNE_HELMET.get(), AetherItems.NEPTUNE_CHESTPLATE.get(), AetherItems.NEPTUNE_LEGGINGS.get(), AetherItems.NEPTUNE_BOOTS.get(), AetherItems.NEPTUNE_GLOVES.get());
    }

    public static boolean hasFullPhoenixSet(LivingEntity entity) {
        return hasArmorSet(entity, AetherItems.PHOENIX_HELMET.get(), AetherItems.PHOENIX_CHESTPLATE.get(), AetherItems.PHOENIX_LEGGINGS.get(), AetherItems.PHOENIX_BOOTS.get(), AetherItems.PHOENIX_GLOVES.get());
    }

    public static boolean hasAnyPhoenixArmor(LivingEntity entity) {
        return hasAnyArmor(entity, AetherItems.PHOENIX_HELMET.get(), AetherItems.PHOENIX_CHESTPLATE.get(), AetherItems.PHOENIX_LEGGINGS.get(), AetherItems.PHOENIX_BOOTS.get(), AetherItems.PHOENIX_GLOVES.get());
    }

    private static boolean hasArmorSet(LivingEntity entity, Item helmet, Item chestplate, Item leggings, Item boots, Item gloves) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(helmet)
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(chestplate)
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(leggings)
                && entity.getItemBySlot(EquipmentSlot.FEET).is(boots)
                && (!AetherConfig.SERVER.require_gloves.get() || findFirstAccessory(entity, gloves).isPresent());
    }

    private static boolean hasAnyArmor(LivingEntity entity, Item helmet, Item chestplate, Item leggings, Item boots, Item gloves) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(helmet)
                || entity.getItemBySlot(EquipmentSlot.CHEST).is(chestplate)
                || entity.getItemBySlot(EquipmentSlot.LEGS).is(leggings)
                || entity.getItemBySlot(EquipmentSlot.FEET).is(boots)
                || findFirstAccessory(entity, gloves).isPresent();
    }

    public static Optional<SlotResult> findFirstAccessory(LivingEntity entity, Item item) {
        return findFirstAccessory(entity, stack -> stack.is(item));
    }

    public static Optional<SlotResult> findFirstAccessory(LivingEntity entity, Predicate<ItemStack> predicate) {
        Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(entity);
        return curiosOpt.flatMap(handler -> handler.findFirstCurio(predicate));
    }
}
