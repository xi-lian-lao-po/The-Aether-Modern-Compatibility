// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/MountableMob.java）
package com.aetherteam.aether.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.mixin.mixins.common.accessor.ServerGamePacketListenerImplAccessor;
import com.aetherteam.aether.network.packet.serverbound.StepHeightPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.network.PacketDistributor;

public interface MountableMob {
    Identifier MOUNT_HEIGHT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "mounted_step_height_increase");
    Identifier DEFAULT_HEIGHT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "default_step_height_increase");
    AttributeModifier STEP_HEIGHT_MODIFIER = new AttributeModifier(MOUNT_HEIGHT_LOCATION, 0.4, AttributeModifier.Operation.ADD_VALUE);
    AttributeModifier DEFAULT_STEP_HEIGHT_MODIFIER = new AttributeModifier(DEFAULT_HEIGHT_LOCATION, -0.1, AttributeModifier.Operation.ADD_VALUE);

    default void riderTick(Mob vehicle) {
        if (vehicle.getControllingPassenger() instanceof Player player) {
            this.setPlayerJumped(player.getData(AetherDataAttachments.AETHER_PLAYER).isJumping());
        }
    }

    default <T extends Mob & MountableMob> void tick(T vehicle) {
        if (vehicle.isAlive()) {
            Entity entity = vehicle.getControllingPassenger();
            if (vehicle.isVehicle() && entity instanceof LivingEntity passenger) {
                if (vehicle.getPlayerJumped() && !vehicle.isMountJumping() && vehicle.canJump()) {
                    vehicle.setMountJumping(true);
                    vehicle.setPlayerJumped(false);
                }
                if (vehicle.onGround()) {
                    vehicle.setPlayerJumped(false);
                    vehicle.setMountJumping(false);
                }
                if (passenger instanceof ServerPlayer serverPlayer) {
                    ServerGamePacketListenerImplAccessor serverGamePacketListenerImplAccessor = (ServerGamePacketListenerImplAccessor) serverPlayer.connection;
                    serverGamePacketListenerImplAccessor.aether$setAboveGroundTickCount(0);
                    serverGamePacketListenerImplAccessor.aether$setAboveGroundVehicleTickCount(0);
                }
            }
        }
    }

    default <T extends Mob & MountableMob> void travel(T vehicle, Vec3 motion) {
        Entity entity = vehicle.getControllingPassenger();
        if (vehicle.isVehicle() && entity instanceof LivingEntity passenger) {

            vehicle.setYRot(passenger.getYRot() % 360.0F);
            vehicle.yRotO = vehicle.getYRot();
            vehicle.setXRot(passenger.getXRot() * 0.5F % 360.0F);
            vehicle.setYBodyRot(vehicle.getYRot());
            vehicle.setYHeadRot(vehicle.yBodyRot);

            float f = passenger.xxa * 0.5F;
            float f1 = passenger.zza;
            if (f1 <= 0.0F) {
                f1 *= 0.25F;
            }

            if (vehicle.getPlayerJumped() && !vehicle.isMountJumping() && vehicle.canJump()) {
                double jumpStrength = vehicle.getMountJumpStrength() * this.jumpFactor();
                vehicle.setDeltaMovement(vehicle.getDeltaMovement().x(), jumpStrength, vehicle.getDeltaMovement().z());
                if (vehicle.hasEffect(MobEffects.JUMP_BOOST)) {
                    MobEffectInstance jumpBoost = vehicle.getEffect(MobEffects.JUMP_BOOST);
                    if (jumpBoost != null) {
                        vehicle.push(0.0, 0.1 * (jumpBoost.getAmplifier() + 1), 0.0);
                    }
                }
                vehicle.needsSync = true;
                vehicle.onJump(vehicle);
            } else if (vehicle.getPlayerJumped() && vehicle.isMountJumping() && vehicle.canJump() && Swim.shouldSwim(vehicle)) {
                vehicle.jumpInFluid(vehicle.level().getFluidState(vehicle.getOnPos()).getFluidType());
                vehicle.needsSync = true;
                vehicle.onJump(vehicle);
            }

            AttributeInstance stepHeight = vehicle.getAttribute(Attributes.STEP_HEIGHT);
            if (stepHeight != null) {
                if (stepHeight.hasModifier(vehicle.getDefaultStepHeightModifier().id())) {
                    stepHeight.removeModifier(vehicle.getDefaultStepHeightModifier().id());
                }
                if (!stepHeight.hasModifier(vehicle.getMountStepHeightModifier().id())) {
                    stepHeight.addTransientModifier(vehicle.getMountStepHeightModifier());
                }
                if (vehicle.level().isClientSide()) {
                    com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new StepHeightPacket(vehicle.getId()));
                }
            }

            if (vehicle.isLocalInstanceAuthoritative()) {
                vehicle.setSpeed(vehicle.getSteeringSpeed());
                this.travelWithInput(new Vec3(f, motion.y, f1));
            } else if (passenger instanceof Player) {
                vehicle.setDeltaMovement(Vec3.ZERO);
            }
            vehicle.calculateEntityAnimation(false);
        } else {

            AttributeInstance stepHeight = vehicle.getAttribute(Attributes.STEP_HEIGHT);
            if (stepHeight != null) {
                if (stepHeight.hasModifier(vehicle.getMountStepHeightModifier().id())) {
                    stepHeight.removeModifier(vehicle.getMountStepHeightModifier().id());
                }
                if (!stepHeight.hasModifier(vehicle.getDefaultStepHeightModifier().id())) {
                    stepHeight.addTransientModifier(vehicle.getDefaultStepHeightModifier());
                }
            }
            this.travelWithInput(motion);
        }
    }

    void travelWithInput(Vec3 motion);

    boolean getPlayerJumped();

    void setPlayerJumped(boolean playerJumped);

    boolean canJump();

    double getMountJumpStrength();

    boolean isMountJumping();

    void setMountJumping(boolean isMountJumping);

    float getSteeringSpeed();

    double jumpFactor();

    default void onJump(Mob vehicle) {
        CommonHooks.onLivingJump(vehicle);
    }

    default AttributeModifier getMountStepHeightModifier() {
        return STEP_HEIGHT_MODIFIER;
    }

    default AttributeModifier getDefaultStepHeightModifier() {
        return DEFAULT_STEP_HEIGHT_MODIFIER;
    }
}
