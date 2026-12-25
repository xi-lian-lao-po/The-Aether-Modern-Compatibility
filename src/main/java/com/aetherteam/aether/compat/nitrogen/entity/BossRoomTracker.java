// 内置 Nitrogen 地牢 Boss 房间边界与玩家追踪器
package com.aetherteam.aether.compat.nitrogen.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record BossRoomTracker<T extends Mob & BossMob<T>>(@Nullable T boss, Vec3 originCoordinates, AABB roomBounds, List<UUID> dungeonPlayers) {

    public boolean isBossWithinRoom() {
        return this.boss != null && this.roomBounds.contains(this.boss.position());
    }

    public boolean isPlayerWithinRoom(Entity entity) {
        return this.roomBounds.contains(entity.position());
    }

    public boolean isPlayerWithinRoomInterior(Entity entity) {
        return this.roomBounds.deflate(1.0, 1.0, 1.0).contains(entity.position());
    }

    public boolean isPlayerTracked(Player player) {
        return this.dungeonPlayers.contains(player.getUUID());
    }

    public void trackPlayers() {
        if (this.boss != null) {
            this.boss.level().getEntities(EntityType.PLAYER, this.roomBounds, Entity::isAlive).forEach(player -> {
                if (!this.isPlayerTracked(player)) {
                    this.boss.onDungeonPlayerAdded(player);
                    this.dungeonPlayers.add(player.getUUID());
                }
            });
            this.dungeonPlayers.removeIf(uuid -> {
                Player player = this.boss.level().getPlayerByUUID(uuid);
                boolean shouldRemove = player != null && (!this.isPlayerWithinRoom(player) || !player.isAlive());
                if (shouldRemove) {
                    this.boss.onDungeonPlayerRemoved(player);
                }
                return shouldRemove;
            });
        }
    }

    public void grantAdvancements(DamageSource damageSource) {
        if (this.boss != null) {
            for (UUID uuid : this.dungeonPlayers) {
                Player player = this.boss.level().getPlayerByUUID(uuid);
                if (player != null) {
                    player.awardKillScore(this.boss, damageSource);
                }
            }
        }
    }

    public void modifyRoom(ModifyPosition function) {
        if (this.boss != null) {
            Level level = this.boss.level();
            for (BlockPos pos : BlockPos.betweenClosed(
                    (int) this.roomBounds.minX, (int) this.roomBounds.minY, (int) this.roomBounds.minZ,
                    (int) this.roomBounds.maxX, (int) this.roomBounds.maxY, (int) this.roomBounds.maxZ)) {
                BlockState state = level.getBlockState(pos);
                BlockState newState = function.convertBlock(level, pos, state);
                if (newState != null) {
                    level.setBlock(pos, newState, 1 | 2);
                }
            }
        }
    }

    public CompoundTag addAdditionalSaveData() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("OriginX", this.originCoordinates.x());
        tag.putDouble("OriginY", this.originCoordinates.y());
        tag.putDouble("OriginZ", this.originCoordinates.z());
        tag.putDouble("RoomBoundsMinX", this.roomBounds.minX);
        tag.putDouble("RoomBoundsMinY", this.roomBounds.minY);
        tag.putDouble("RoomBoundsMinZ", this.roomBounds.minZ);
        tag.putDouble("RoomBoundsMaxX", this.roomBounds.maxX);
        tag.putDouble("RoomBoundsMaxY", this.roomBounds.maxY);
        tag.putDouble("RoomBoundsMaxZ", this.roomBounds.maxZ);
        tag.putInt("DungeonPlayersSize", this.dungeonPlayers.size());
        for (int i = 0; i < this.dungeonPlayers.size(); i++) {
            tag.putString("Player" + i, this.dungeonPlayers.get(i).toString());
        }
        return tag;
    }

    public static <T extends Mob & BossMob<T>> BossRoomTracker<T> readAdditionalSaveData(CompoundTag tag, T boss) {
        double originX = tag.getDoubleOr("OriginX", 0.0);
        double originY = tag.getDoubleOr("OriginY", 0.0);
        double originZ = tag.getDoubleOr("OriginZ", 0.0);
        Vec3 origin = new Vec3(originX, originY, originZ);
        double minX = tag.getDoubleOr("RoomBoundsMinX", 0.0);
        double minY = tag.getDoubleOr("RoomBoundsMinY", 0.0);
        double minZ = tag.getDoubleOr("RoomBoundsMinZ", 0.0);
        double maxX = tag.getDoubleOr("RoomBoundsMaxX", 0.0);
        double maxY = tag.getDoubleOr("RoomBoundsMaxY", 0.0);
        double maxZ = tag.getDoubleOr("RoomBoundsMaxZ", 0.0);
        AABB bounds = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        List<UUID> players = new ArrayList<>();
        int size = tag.getIntOr("DungeonPlayersSize", 0);
        for (int i = 0; i < size; i++) {
            tag.getString("Player" + i).ifPresent(str -> {
                try {
                    players.add(UUID.fromString(str));
                } catch (IllegalArgumentException ignored) {
                }
            });
        }
        return new BossRoomTracker<>(boss, origin, bounds, players);
    }

    @FunctionalInterface
    public interface ModifyPosition {
        @Nullable
        BlockState convertBlock(Level level, BlockPos blockPos, BlockState oldState);
    }
}
