// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：event/hooks/EntityHooks.java）
package com.aetherteam.aether.event.hooks;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.effect.AetherEffects;
import com.aetherteam.aether.entity.ai.goal.BeeGrowBerryBushGoal;
import com.aetherteam.aether.entity.ai.goal.FoxEatBerryBushGoal;
import com.aetherteam.aether.entity.monster.Swet;
import com.aetherteam.aether.entity.monster.dungeon.boss.Slider;
import com.aetherteam.aether.entity.monster.dungeon.boss.ValkyrieQueen;
import com.aetherteam.aether.entity.passive.FlyingCow;
import com.aetherteam.aether.entity.passive.MountableAnimal;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.accessories.AccessoryItem;
import com.aetherteam.aether.item.accessories.SlotIdentifierHolder;
import com.aetherteam.aether.item.accessories.cape.CapeItem;
import com.aetherteam.aether.item.accessories.gloves.GlovesItem;
import com.aetherteam.aether.item.accessories.miscellaneous.ShieldOfRepulsionItem;
import com.aetherteam.aether.item.accessories.pendant.PendantItem;
import com.aetherteam.aether.item.miscellaneous.bucket.SkyrootBucketItem;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class EntityHooks {

    public static void addGoals(Entity entity) {
        if (entity.getClass() == Bee.class) {
            Bee bee = (Bee) entity;
            bee.getGoalSelector().addGoal(7, new BeeGrowBerryBushGoal(bee));
        } else if (entity.getClass() == Fox.class) {
            Fox fox = (Fox) entity;
            fox.goalSelector.addGoal(10, new FoxEatBerryBushGoal(fox, 1.2F, 12, 1));
        }
    }

    public static boolean canMobSpawnWithAccessories(Entity entity) {
        EntityType<?> entityType = entity.getType();
        return entity instanceof Mob &&
                (entityType == EntityType.ZOMBIE || entityType == EntityType.ZOMBIE_VILLAGER || entityType == EntityType.HUSK || entityType == EntityType.SKELETON || entityType == EntityType.STRAY || entityType == EntityType.PIGLIN);
    }

    public static void spawnWithAccessories(Entity entity, DifficultyInstance difficulty) {
        if (entity instanceof Mob mob && mob.level() instanceof ServerLevel) {
            RandomSource random = mob.getRandom();
            EntityType<?> entityType = mob.getType();
            String[] allSlots = { GlovesItem.getStaticIdentifier(), PendantItem.getStaticIdentifier() };
            String[] gloveSlots = { GlovesItem.getStaticIdentifier() };
            if (entityType == EntityType.PIGLIN) {
                if (mob instanceof AbstractPiglin abstractPiglin && abstractPiglin.isAdult()) {
                    for (String identifier : allSlots) {
                        if (random.nextFloat() < 0.1F) {
                            equipAccessory(mob, identifier, EquipmentAssets.GOLD);
                        }
                    }
                }
            } else {
                boolean fullyArmored = true;
                for (EquipmentSlot equipmentslot : EquipmentSlot.values()) {
                    if (equipmentslot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                        ItemStack itemStack = mob.getItemBySlot(equipmentslot);
                        if (itemStack.isEmpty()) {
                            fullyArmored = false;
                            break;
                        }
                    }
                }
                if (fullyArmored && random.nextInt(4) == 1) {
                    Equippable equippable = mob.getItemBySlot(EquipmentSlot.CHEST).get(DataComponents.EQUIPPABLE);
                    if (equippable != null && equippable.assetId().isPresent()) {
                        ResourceKey<EquipmentAsset> assetId = equippable.assetId().get();
                        for (String identifier : gloveSlots) {
                            equipAccessory(mob, identifier, assetId);
                        }
                    }
                }
            }
            enchantAccessories(mob, difficulty, allSlots);
        }
    }

    private static void equipAccessory(Mob mob, String identifier, ResourceKey<EquipmentAsset> armorAsset) {
        CuriosApi.getCuriosInventory(mob).ifPresent(curios -> {
            curios.getStacksHandler(identifier).ifPresent(handler -> {
                if (handler.getSlots() > 0 && handler.getStacks().getStackInSlot(0).isEmpty()) {
                    Item item = getEquipmentForSlot(identifier, armorAsset);
                    if (item != null) {
                        handler.getStacks().setStackInSlot(0, new ItemStack(item));
                    }
                }
            });
        });
    }

    @Nullable
    private static Item getEquipmentForSlot(String identifier, ResourceKey<EquipmentAsset> armorAsset) {
        if (identifier.equals(GlovesItem.getStaticIdentifier())) {
            if (armorAsset.equals(EquipmentAssets.LEATHER)) {
                return AetherItems.LEATHER_GLOVES.get();
            } else if (armorAsset.equals(EquipmentAssets.GOLD)) {
                return AetherItems.GOLDEN_GLOVES.get();
            } else if (armorAsset.equals(EquipmentAssets.CHAINMAIL)) {
                return AetherItems.CHAINMAIL_GLOVES.get();
            } else if (armorAsset.equals(EquipmentAssets.IRON)) {
                return AetherItems.IRON_GLOVES.get();
            } else if (armorAsset.equals(EquipmentAssets.DIAMOND)) {
                return AetherItems.DIAMOND_GLOVES.get();
            }
        } else if (identifier.equals(PendantItem.getStaticIdentifier())) {
            if (armorAsset.equals(EquipmentAssets.IRON)) {
                return AetherItems.IRON_PENDANT.get();
            } else if (armorAsset.equals(EquipmentAssets.GOLD)) {
                return AetherItems.GOLDEN_PENDANT.get();
            }
        }
        return null;
    }

    private static void enchantAccessories(Mob mob, DifficultyInstance difficulty, String[] allowedSlots) {
        RandomSource random = mob.getRandom();
        float chanceMultiplier = difficulty.getSpecialMultiplier();
        CuriosApi.getCuriosInventory(mob).ifPresent(curios -> {
            for (String identifier : allowedSlots) {
                curios.getStacksHandler(identifier).ifPresent(handler -> {
                    if (handler.getSlots() > 0) {
                        ItemStack itemStack = handler.getStacks().getStackInSlot(0);
                        if (!itemStack.isEmpty() && random.nextFloat() < 0.5F * chanceMultiplier) {
                            handler.getStacks().setStackInSlot(0, EnchantmentHelper.enchantItem(random, itemStack, (int) (5.0F + chanceMultiplier * (float) random.nextInt(18)), mob.registryAccess(), Optional.of(mob.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT))));
                        }
                    }
                });
            }
        });
    }

    public static boolean dismountPrevention(Entity rider, Entity mount, boolean dismounting) {
        if (dismounting && rider.isShiftKeyDown()) {
            return (mount instanceof MountableAnimal && !mount.onGround() && !mount.isInFluidType() && !mount.isPassenger()) || (mount instanceof Swet swet && !swet.isFriendly());
        }
        return false;
    }

    public static void trackMount(Entity mount, boolean dismounting) {
        if (mount instanceof MountableAnimal mountableAnimal) {
            mountableAnimal.setHasPassenger(!dismounting);
        }
    }

    public static void launchMount(Player player) {
        Entity mount = player.getVehicle();
        if (player.isPassenger() && mount != null) {
            if (mount.level().getBlockStates(mount.getBoundingBox()).anyMatch((state) -> state.is(AetherBlocks.BLUE_AERCLOUD.get()))) {
                if (player.level().isClientSide()) {
                    mount.setDeltaMovement(mount.getDeltaMovement().x(), 2.0, mount.getDeltaMovement().z());
                }
            }
        }
    }

    public static void skyrootBucketMilking(Entity target, Player player, InteractionHand hand) {
        if ((target instanceof Cow || target instanceof FlyingCow) && !((Animal) target).isBaby()) {
            ItemStack heldStack = player.getItemInHand(hand);
            if (heldStack.is(AetherItems.SKYROOT_BUCKET.get())) {
                if (target instanceof FlyingCow) {
                    player.playSound(AetherSoundEvents.ENTITY_FLYING_COW_MILK.get(), 1.0F, 1.0F);
                } else {
                    player.playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
                }
                ItemStack filledBucket = ItemUtils.createFilledResult(heldStack, player, AetherItems.SKYROOT_MILK_BUCKET.get().getDefaultInstance());
                player.swing(hand);
                player.setItemInHand(hand, filledBucket);
            }
        }
    }

    public static Optional<InteractionResult> pickupBucketable(Entity target, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        Optional<InteractionResult> interactionResult = Optional.empty();
        if (heldStack.is(AetherItems.SKYROOT_WATER_BUCKET.get())) {
            if (target instanceof Bucketable bucketable && target instanceof LivingEntity livingEntity && livingEntity.isAlive()) {
                ItemStack bucketStack = bucketable.getBucketItemStack();
                bucketStack = SkyrootBucketItem.swapBucketType(bucketStack);
                if (!bucketStack.isEmpty()) {
                    target.playSound(bucketable.getPickupSound(), 1.0F, 1.0F);
                    bucketable.saveToBucketTag(bucketStack);
                    ItemStack filledStack = ItemUtils.createFilledResult(heldStack, player, bucketStack, false);
                    player.setItemInHand(hand, filledStack);
                    Level level = livingEntity.level();
                    if (!level.isClientSide()) {
                        CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer) player, bucketStack);
                    }
                    target.discard();
                    interactionResult = Optional.of(level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
                } else {
                    interactionResult = Optional.of(InteractionResult.FAIL);
                }
            }
        }
        return interactionResult;
    }

    public static Optional<InteractionResult> interactWithArmorStand(Entity target, Player player, ItemStack stack, Vec3 pos, InteractionHand hand) {
        if (target instanceof ArmorStand armorStand) {
            if (armorStand.level().isClientSide()) {
                return Optional.of(InteractionResult.SUCCESS);
            }
            if (!stack.isEmpty()) {
                if (stack.is(AetherTags.Items.ACCESSORIES)) {
                    String identifier = null;
                    if (stack.getItem() instanceof SlotIdentifierHolder slotIdentifierHolder) {
                        identifier = slotIdentifierHolder.getIdentifier();
                    }
                    if (identifier != null) {
                        Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(armorStand);
                        if (curiosOpt.isPresent()) {
                            Optional<ICurioStacksHandler> handlerOpt = curiosOpt.get().getStacksHandler(identifier);
                            if (handlerOpt.isPresent() && handlerOpt.get().getSlots() > 0) {
                                ICurioStacksHandler handler = handlerOpt.get();
                                ItemStack itemStack = handler.getStacks().getStackInSlot(0);
                                if (stack.getItem() instanceof AccessoryItem accessoryItem) {
                                    SlotContext slotContext = new SlotContext(identifier, armorStand, 0, false, true);
                                    handler.getStacks().setStackInSlot(0, stack.copy());
                                    if (accessoryItem instanceof GlovesItem glovesItem) {
                                        armorStand.level().playSound(null, armorStand.blockPosition(), glovesItem.getEquipSound(slotContext, stack).soundEvent(), armorStand.getSoundSource(), 1, 1);
                                    } else if (accessoryItem instanceof PendantItem pendantItem) {
                                        armorStand.level().playSound(null, armorStand.blockPosition(), pendantItem.getEquipSound(slotContext, stack).soundEvent(), armorStand.getSoundSource(), 1, 1);
                                    } else {
                                        armorStand.level().playSound(null, armorStand.blockPosition(), SoundEvents.ARMOR_EQUIP_GENERIC.value(), armorStand.getSoundSource(), 1, 1);
                                    }
                                    if (identifier.equals(GlovesItem.getStaticIdentifier())) {
                                        armorStand.setShowArms(true);
                                    }
                                    if (!player.isCreative()) {
                                        int count = stack.getCount();
                                        stack.shrink(count);
                                    }
                                    if (!itemStack.isEmpty()) {
                                        player.setItemInHand(hand, itemStack);
                                    }
                                    return Optional.of(InteractionResult.SUCCESS);
                                }
                            }
                        }
                    }
                }
            } else {
                String identifier = slotToUnequip(armorStand, pos);
                if (identifier != null) {
                    Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(armorStand);
                    if (curiosOpt.isPresent()) {
                        Optional<ICurioStacksHandler> handlerOpt = curiosOpt.get().getStacksHandler(identifier);
                        if (handlerOpt.isPresent() && handlerOpt.get().getSlots() > 0) {
                            ICurioStacksHandler handler = handlerOpt.get();
                            ItemStack itemStack = handler.getStacks().getStackInSlot(0);
                            if (!itemStack.isEmpty()) {
                                player.setItemInHand(hand, itemStack);
                                handler.getStacks().setStackInSlot(0, ItemStack.EMPTY);
                                return Optional.of(InteractionResult.SUCCESS);
                            }
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    @Nullable
    private static String slotToUnequip(ArmorStand armorStand, Vec3 pos) {
        boolean isSmall = armorStand.isSmall();
        Direction.Axis axis = armorStand.getDirection().getAxis();
        double x = isSmall ? pos.x * 2.0 : pos.x;
        double z = isSmall ? pos.z * 2.0 : pos.z;
        double front = axis == Direction.Axis.X ? z : x;
        double vertical = isSmall ? pos.y * 2.0 : pos.y;
        String glovesIdentifier = GlovesItem.getStaticIdentifier();
        String pendantIdentifier = PendantItem.getStaticIdentifier();
        String capeIdentifier = CapeItem.getStaticIdentifier();
        String shieldIdentifier = ShieldOfRepulsionItem.getStaticIdentifier();
        if (!getItemByIdentifier(armorStand, glovesIdentifier).isEmpty()
                && Math.abs(front) >= (isSmall ? 0.15 : 0.2)
                && vertical >= (isSmall ? 0.65 : 0.75)
                && vertical < 1.15) {
            return glovesIdentifier;
        } else if (!getItemByIdentifier(armorStand, pendantIdentifier).isEmpty()
                && vertical >= (isSmall ? 1.2 : 1.3)
                && vertical < 0.9 + (isSmall ? 0.8 : 0.6)) {
            return pendantIdentifier;
        } else if (!getItemByIdentifier(armorStand, capeIdentifier).isEmpty()
                && vertical >= (isSmall ? 1.0 : 1.1)
                && vertical < (isSmall ? 1.7 : 1.4)) {
            return capeIdentifier;
        } else if (!getItemByIdentifier(armorStand, shieldIdentifier).isEmpty()
                && vertical >= (isSmall ? 0.9 : 1.0)
                && vertical < (isSmall ? 1.5 : 1.2)) {
            return shieldIdentifier;
        }
        return null;
    }

    private static ItemStack getItemByIdentifier(ArmorStand armorStand, String identifier) {
        return CuriosApi.getCuriosInventory(armorStand)
                .flatMap(curios -> curios.getStacksHandler(identifier))
                .filter(handler -> handler.getSlots() > 0)
                .map(handler -> handler.getStacks().getStackInSlot(0))
                .orElse(ItemStack.EMPTY);
    }

    public static boolean preventEntityHooked(Entity projectileEntity, HitResult rayTraceResult) {
        if (rayTraceResult instanceof EntityHitResult entityHitResult) {
            return entityHitResult.getEntity().getType().builtInRegistryHolder().is(AetherTags.Entities.UNHOOKABLE) && projectileEntity instanceof FishingHook;
        }
        return false;
    }

    public static boolean preventSliderShieldBlock(DamageSource source) {
        return source.getEntity() instanceof Slider;
    }

    public static boolean lightningHitKeys(Entity entity) {
        if (entity instanceof ItemEntity itemEntity) {
            return itemEntity.getItem().is(AetherTags.Items.DUNGEON_KEYS);
        } else {
            return false;
        }
    }

    public static boolean thunderCrystalHitItems(Entity entity, LightningBolt lightning) {
        if (entity instanceof ItemEntity) {
            if (lightning.hasData(AetherDataAttachments.LIGHTNING_TRACKER)) {
                return lightning.getData(AetherDataAttachments.LIGHTNING_TRACKER).getOwner(lightning.level()) instanceof ValkyrieQueen;
            }
        }
        return false;
    }

    public static void trackDrops(LivingEntity entity, Collection<ItemEntity> itemDrops) {
        if (entity instanceof Player player) {
            itemDrops.forEach(itemEntity -> itemEntity.getData(AetherDataAttachments.DROPPED_ITEM).setOwner(player));
        }
    }

    public static List<ItemStack> handleEntityAccessoryDrops(LivingEntity entity, List<ItemStack> itemStacks, boolean recentlyHit, int looting) {
        if (entity instanceof Mob mob) {
            String[] allSlots = { GlovesItem.getStaticIdentifier(), PendantItem.getStaticIdentifier() };
            for (String identifier : allSlots) {
                if (!itemStacks.isEmpty()) {
                    ItemStack itemStack = itemStacks.getFirst();
                    float f = mob.getData(AetherDataAttachments.MOB_ACCESSORY).getEquipmentDropChance(identifier);
                    boolean flag = f > 1.0F;
                    if (!itemStack.isEmpty()) {
                        itemStacks.removeIf((stack) -> ItemStack.isSameItemSameComponents(stack, itemStack));
                    }
                    if (!itemStack.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.VANISHING_CURSE), itemStack) == 0 && recentlyHit && Math.max(mob.getRandom().nextFloat() - (float) looting * 0.01F, 0.0F) < f) {
                        if (!flag && itemStack.isDamageableItem()) {
                            itemStack.setDamageValue(itemStack.getMaxDamage() - mob.getRandom().nextInt(1 + mob.getRandom().nextInt(Math.max(itemStack.getMaxDamage() - 3, 1))));
                        }
                        itemStacks.add(itemStack);
                    }
                }
            }
        }
        return itemStacks;
    }

    public static int modifyExperience(LivingEntity entity, int experience) {
        if (entity instanceof Mob mob && mob.hasData(AetherDataAttachments.MOB_ACCESSORY)) {
            Optional<ICuriosItemHandler> curiosOpt = CuriosApi.getCuriosInventory(entity);
            if (curiosOpt.isPresent() && experience > 0) {
                ICuriosItemHandler curios = curiosOpt.get();
                String[] allSlots = { GlovesItem.getStaticIdentifier(), PendantItem.getStaticIdentifier() };
                for (String identifier : allSlots) {
                    Optional<ICurioStacksHandler> handlerOpt = curios.getStacksHandler(identifier);
                    if (handlerOpt.isPresent() && handlerOpt.get().getSlots() > 0) {
                        ItemStack stack = handlerOpt.get().getStacks().getStackInSlot(0);
                        if (!stack.isEmpty() && mob.getData(AetherDataAttachments.MOB_ACCESSORY).getEquipmentDropChance(identifier) <= 1.0F) {
                            experience += 1 + mob.getRandom().nextInt(3);
                        }
                    }
                }
            }
        }
        return experience;
    }

    public static boolean preventInebriation(LivingEntity livingEntity, MobEffectInstance appliedInstance) {
        return livingEntity.hasEffect(AetherEffects.REMEDY) && appliedInstance.getEffect().value() == AetherEffects.INEBRIATION.get();
    }

    public static boolean preventSplit(Mob mob) {
        return mob.getType().builtInRegistryHolder().is(AetherTags.Entities.SWETS);
    }
}
