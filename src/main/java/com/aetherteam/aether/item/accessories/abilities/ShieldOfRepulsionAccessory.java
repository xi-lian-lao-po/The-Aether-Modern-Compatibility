// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/abilities/ShieldOfRepulsionAccessory.java）
package com.aetherteam.aether.item.accessories.abilities;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.compat.nitrogen.ConstantsUtil;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/**
 * 斥力盾反击弹射物逻辑。
 */
public interface ShieldOfRepulsionAccessory {

    static void deflectProjectile(ProjectileImpactEvent event, HitResult hitResult, Projectile projectile) {
        if (hitResult.getType() == HitResult.Type.ENTITY && hitResult instanceof EntityHitResult entityHitResult) {
            if (entityHitResult.getEntity() instanceof LivingEntity impactedLiving) {
                if (projectile.getType().builtInRegistryHolder().is(AetherTags.Entities.DEFLECTABLE_PROJECTILES)) {
                    SlotResult slotResult = EquipmentUtil.getAccessory(impactedLiving, AetherItems.SHIELD_OF_REPULSION.get());
                    if (slotResult != null) {
                        Vec3 motion = impactedLiving.getDeltaMovement();
                        if (impactedLiving instanceof Player player) {
                            var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
                            if (!data.isMoving() || (data.isMoving() && motion.x() == 0.0 && (motion.y() == ConstantsUtil.DEFAULT_DELTA_MOVEMENT_Y || motion.y() == 0.0) && motion.z() == 0.0)) {
                                if (player.level().isClientSide()) {
                                    data.setProjectileImpactedMaximum(150);
                                    data.setProjectileImpactedTimer(150);
                                }
                                handleDeflection(event, projectile, player, slotResult);
                            }
                        } else {
                            if (motion.x() == 0.0 && (motion.y() == ConstantsUtil.DEFAULT_DELTA_MOVEMENT_Y || motion.y() == 0.0) && motion.z() == 0.0) {
                                handleDeflection(event, projectile, impactedLiving, slotResult);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void handleDeflection(ProjectileImpactEvent event, Projectile projectile, LivingEntity impactedLiving, SlotResult slotResult) {
        event.setCanceled(true);
        if (!impactedLiving.equals(projectile.getOwner())) {
            projectile.deflect(ProjectileDeflection.REVERSE, impactedLiving, EntityReference.of(projectile.getOwner()), false);
            projectile.setDeltaMovement(projectile.getDeltaMovement().scale(0.25));
            if (impactedLiving.level() instanceof ServerLevel serverLevel) {
                slotResult.stack().hurtAndBreak(1, serverLevel, impactedLiving, item -> CuriosApi.broadcastCurioBreakEvent(slotResult.slotContext()));
            }
        }
    }
}
