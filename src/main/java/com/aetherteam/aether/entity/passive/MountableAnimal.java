// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/passive/MountableAnimal.java）
package com.aetherteam.aether.entity.passive;

import com.aetherteam.aether.entity.MountableMob;
import com.aetherteam.aether.entity.NotGrounded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public abstract class MountableAnimal extends AetherAnimal implements MountableMob, NotGrounded {
    private static final EntityDataAccessor<Boolean> DATA_SADDLE_ID = SynchedEntityData.defineId(MountableAnimal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_PLAYER_JUMPED_ID = SynchedEntityData.defineId(MountableAnimal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_MOUNT_JUMPING_ID = SynchedEntityData.defineId(MountableAnimal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_PLAYER_CROUCHED_ID = SynchedEntityData.defineId(MountableAnimal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ENTITY_ON_GROUND_ID = SynchedEntityData.defineId(MountableAnimal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_PASSENGER_ID = SynchedEntityData.defineId(MountableAnimal.class, EntityDataSerializers.BOOLEAN);

    protected MountableAnimal(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SADDLE_ID, false);
        builder.define(DATA_PLAYER_JUMPED_ID, false);
        builder.define(DATA_MOUNT_JUMPING_ID, false);
        builder.define(DATA_PLAYER_CROUCHED_ID, false);
        builder.define(DATA_ENTITY_ON_GROUND_ID, true);;
        builder.define(DATA_HAS_PASSENGER_ID, false);
    }

    @Override
    public void tick() {
        this.tick(this);
        this.riderTick();
        super.tick();
        if (this.onGround()) {
            this.setEntityOnGround(true);
        }
        if (this.getPlayerJumped()) {
            this.setEntityOnGround(false);
        }
        if (!this.hasPassenger() && this.getControllingPassenger() != null) {
            this.ejectPassengers();
        }
    }

    public void riderTick() {
        this.riderTick(this);
    }

    @Override
    public void travel(Vec3 vector3d) {
        this.travel(this, vector3d);
    }

    @Override
    public void travelWithInput(Vec3 travelVec) {
        super.travel(travelVec);
    }

    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        this.setEntityOnGround(false);
    }

    @Override
    public InteractionResult mobInteract(Player playerEntity, InteractionHand hand) {
        boolean flag = this.isFood(playerEntity.getItemInHand(hand));
        if (!flag && this.isSaddled() && !this.isVehicle() && !playerEntity.isSecondaryUseActive()) {
            if (!this.level().isClientSide()) {
                playerEntity.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        } else {
            InteractionResult interactionResult = super.mobInteract(playerEntity, hand);
            if (!interactionResult.consumesAction()) {
                ItemStack itemstack = playerEntity.getItemInHand(hand);
                if (itemstack.is(Items.SADDLE) && this.isSaddleable() && !this.isSaddled()) {
                    if (!this.level().isClientSide()) {
                        this.equipSaddle(itemstack.copyWithCount(1), SoundSource.NEUTRAL);
                        if (!playerEntity.getAbilities().instabuild) {
                            itemstack.shrink(1);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            } else {
                return interactionResult;
            }
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity livingEntity) {
        Direction direction = this.getMotionDirection();
        if (direction.getAxis() != Direction.Axis.Y) {
            int[][] offsets = DismountHelper.offsetsForDirection(direction);
            BlockPos blockPos = this.blockPosition();
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (Pose pose : livingEntity.getDismountPoses()) {
                AABB bounds = livingEntity.getLocalBoundsForPose(pose);
                for (int[] offset : offsets) {
                    mutableBlockPos.set(blockPos.getX() + offset[0], blockPos.getY(), blockPos.getZ() + offset[1]);
                    double d0 = this.level().getBlockFloorHeight(mutableBlockPos);
                    if (DismountHelper.isBlockFloorValid(d0)) {
                        Vec3 vector3d = Vec3.upFromBottomCenterOf(mutableBlockPos, d0);
                        if (DismountHelper.canDismountTo(this.level(), livingEntity, bounds.move(vector3d))) {
                            livingEntity.setPose(pose);
                            return vector3d;
                        }
                    }
                }
            }
        }
        return super.getDismountLocationForPassenger(livingEntity);
    }

    @Override
    protected void dropEquipment(ServerLevel level) {
        super.dropEquipment(level);
        if (this.isSaddled() && this.getItemBySlot(EquipmentSlot.SADDLE).isEmpty()) {
            this.spawnAtLocation(level, Items.SADDLE);
        }
    }

    @Override
    public boolean canUseSlot(EquipmentSlot slot) {
        return slot != EquipmentSlot.SADDLE ? super.canUseSlot(slot) : this.isSaddleable();
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.getFirstPassenger() instanceof LivingEntity livingEntity && this.isSaddled()) {
            return livingEntity;
        }
        return null;
    }

    @Override
    protected boolean canRide(Entity entityIn) {
        return true;
    }

    public void equipSaddle(ItemStack stack, @Nullable SoundSource soundCategory) {
        this.setSaddled(true);
        if (!stack.isEmpty()) {
            this.setItemSlot(EquipmentSlot.SADDLE, stack);
        }
        if (soundCategory != null && this.getSaddledSound() != null) {
            this.level().playSound(null, this, this.getSaddledSound(), soundCategory, 0.5F, 1.0F);
        }
    }

    public boolean isSaddleable() {
        return this.isAlive() && !this.isBaby();
    }

    public boolean isSaddled() {
        return this.getEntityData().get(DATA_SADDLE_ID) || !this.getItemBySlot(EquipmentSlot.SADDLE).isEmpty();
    }

    public void setSaddled(boolean isSaddled) {
        this.getEntityData().set(DATA_SADDLE_ID, isSaddled);
        if (!isSaddled && !this.getItemBySlot(EquipmentSlot.SADDLE).isEmpty()) {
            this.setItemSlot(EquipmentSlot.SADDLE, ItemStack.EMPTY);
        }
    }

    public boolean getPlayerJumped() {
        return this.getEntityData().get(DATA_PLAYER_JUMPED_ID);
    }

    public void setPlayerJumped(boolean playerJumped) {
        this.getEntityData().set(DATA_PLAYER_JUMPED_ID, playerJumped);
    }

    public boolean isMountJumping() {
        return this.getEntityData().get(DATA_MOUNT_JUMPING_ID);
    }

    public void setMountJumping(boolean isMountJumping) {
        this.getEntityData().set(DATA_MOUNT_JUMPING_ID, isMountJumping);
    }

    public boolean playerTriedToCrouch() {
        return this.getEntityData().get(DATA_PLAYER_CROUCHED_ID);
    }

    public void setPlayerTriedToCrouch(boolean playerTriedToCrouch) {
        this.getEntityData().set(DATA_PLAYER_CROUCHED_ID, playerTriedToCrouch);
    }

    @Override
    public boolean isEntityOnGround() {
        return this.getEntityData().get(DATA_ENTITY_ON_GROUND_ID);
    }

    @Override
    public void setEntityOnGround(boolean onGround) {
        this.getEntityData().set(DATA_ENTITY_ON_GROUND_ID, onGround);
    }

    public boolean hasPassenger() {
        return this.getEntityData().get(DATA_HAS_PASSENGER_ID);
    }

    public void setHasPassenger(boolean hasPassenger) {
        this.getEntityData().set(DATA_HAS_PASSENGER_ID, hasPassenger);
    }

    @Override
    public boolean canJump() {
        return this.isSaddled() && this.onGround();
    }

    @Override
    public double getMountJumpStrength() {
        return 1.8;
    }

    @Override
    public float getSteeringSpeed() {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.625F;
    }

    @Override
    public float getFlyingSpeed() {
        return this.getControllingPassenger() != null ? this.getSteeringSpeed() * 0.25F : 0.02F;
    }

    @Override
    public double jumpFactor() {
        return this.getBlockJumpFactor();
    }

    @Nullable
    protected SoundEvent getSaddledSound() {
        return null;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Saddled", this.isSaddled());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSaddled(input.getBooleanOr("Saddled", this.isSaddled()));
    }
}
