// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：event/listeners/EntityListener.java）
package com.aetherteam.aether.event.listeners;

import com.aetherteam.aether.event.hooks.EntityHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.event.CurioDropsEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class EntityListener {

    public static void listen(IEventBus bus) {
        bus.addListener(EntityListener::onEntityJoin);
        bus.addListener(EntityListener::onMountEntity);
        bus.addListener(EntityListener::onRiderTick);
        bus.addListener(EntityListener::onInteractWithEntity);
        bus.addListener(EntityListener::onProjectileHitEntity);
        bus.addListener(EntityListener::onShieldBlock);
        bus.addListener(EntityListener::onLightningStrike);
        bus.addListener(EntityListener::onPlayerDrops);
        bus.addListener(EntityListener::onDropExperience);
        bus.addListener(EntityListener::onEffectApply);
        bus.addListener(EntityListener::onEntitySplit);
        bus.addListener(EntityListener::onLoadPlayerFile);
        bus.addListener(EntityListener::onCurioDrops);
    }

    public static void onCurioDrops(CurioDropsEvent event) {
        LivingEntity entity = event.getEntity();
        Collection<ItemEntity> drops = event.getDrops();
        List<ItemStack> droppedStacks = new ArrayList<>();
        for (ItemEntity itemEntity : drops) {
            droppedStacks.add(itemEntity.getItem());
        }
        List<ItemStack> result = EntityHooks.handleEntityAccessoryDrops(entity, droppedStacks, event.isRecentlyHit(), event.getLootingLevel());
        drops.clear();
        for (ItemStack stack : result) {
            if (!stack.isEmpty()) {
                drops.add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), stack));
            }
        }
    }

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        EntityHooks.addGoals(entity);
    }

    public static void onMountEntity(EntityMountEvent event) {
        Entity riderEntity = event.getEntityMounting();
        Entity mountEntity = event.getEntityBeingMounted();
        boolean isDismounting = event.isDismounting();
        if (EntityHooks.dismountPrevention(riderEntity, mountEntity, isDismounting)) {
            event.setCanceled(true);
        } else {
            EntityHooks.trackMount(mountEntity, isDismounting);
        }
    }

    public static void onRiderTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        EntityHooks.launchMount(player);
    }

    public static void onInteractWithEntity(PlayerInteractEvent.EntityInteractSpecific event) {
        Entity targetEntity = event.getTarget();
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        Vec3 position = event.getLocalPos();
        InteractionHand interactionHand = event.getHand();
        EntityHooks.skyrootBucketMilking(targetEntity, player, interactionHand);
        Optional<InteractionResult> result = EntityHooks.pickupBucketable(targetEntity, player, interactionHand);
        if (result.isEmpty()) {
            result = EntityHooks.interactWithArmorStand(targetEntity, player, itemStack, position, interactionHand);
        }
        result.ifPresent(event::setCancellationResult);
        event.setCanceled(result.isPresent());
    }

    public static void onProjectileHitEntity(ProjectileImpactEvent event) {
        Entity projectileEntity = event.getEntity();
        HitResult rayTraceResult = event.getRayTraceResult();
        if (EntityHooks.preventEntityHooked(projectileEntity, rayTraceResult)) event.setCanceled(true);
    }

    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (event.getBlocked() && EntityHooks.preventSliderShieldBlock(event.getDamageSource())) {
            event.setBlocked(false);
        }
    }

    public static void onLightningStrike(EntityStruckByLightningEvent event) {
        Entity entity = event.getEntity();
        LightningBolt lightningBolt = event.getLightning();
        if (EntityHooks.lightningHitKeys(entity) || EntityHooks.thunderCrystalHitItems(entity, lightningBolt)) {
            event.setCanceled(true);
        }
    }

    public static void onPlayerDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        Collection<ItemEntity> itemDrops = event.getDrops();
        EntityHooks.trackDrops(entity, itemDrops);
    }

    public static void onDropExperience(LivingExperienceDropEvent event) {
        LivingEntity livingEntity = event.getEntity();
        int experience = event.getDroppedExperience();
        int newExperience = EntityHooks.modifyExperience(livingEntity, experience);
        event.setDroppedExperience(newExperience);
    }

    public static void onEffectApply(MobEffectEvent.Applicable event) {
        LivingEntity livingEntity = event.getEntity();
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (EntityHooks.preventInebriation(livingEntity, effectInstance)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    public static void onEntitySplit(MobSplitEvent event) {
        Mob mob = event.getParent();
        if (EntityHooks.preventSplit(mob)) {
            event.setCanceled(true);
        }
    }

    public static void onLoadPlayerFile(PlayerEvent.LoadFromFile event) {
        // 26.1.2 迁移直接使用 Curios，无需从旧版 Curios 存档向 Accessories 转换
    }
}
