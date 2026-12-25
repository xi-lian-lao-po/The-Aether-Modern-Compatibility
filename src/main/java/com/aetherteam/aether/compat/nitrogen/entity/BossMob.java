// 内置 Nitrogen 地牢 Boss 通用接口（支持 26.1.2 ValueInput/ValueOutput 与网络生成同步）
package com.aetherteam.aether.compat.nitrogen.entity;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public interface BossMob<T extends Mob & BossMob<T>> {
    TargetingConditions NON_COMBAT = TargetingConditions.forNonCombat();

    @SuppressWarnings("unchecked")
    private T self() {
        return (T) this;
    }

    Component getBossName();

    void setBossName(Component component);

    boolean isBossFight();

    void setBossFight(boolean isFighting);

    @Nullable
    BossRoomTracker<T> getDungeon();

    void setDungeon(@Nullable BossRoomTracker<T> dungeon);

    default void trackDungeon() {
        if (this.getDungeon() != null) {
            this.getDungeon().trackPlayers();
            if (this.isBossFight() && (this.getDungeon().dungeonPlayers().isEmpty() || !this.getDungeon().isBossWithinRoom())) {
                this.reset();
            }
        }
    }

    default void displayTooFarMessage(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("gui.nitrogen_internals.boss.message.far"));
    }

    default void onDungeonPlayerAdded(@Nullable Player player) {
    }

    default void onDungeonPlayerRemoved(@Nullable Player player) {
    }

    void reset();

    default void tearDownRoom() {
        if (this.getDungeon() != null) {
            this.getDungeon().modifyRoom(this::convertBlock);
        }
    }

    void closeRoom();

    void openRoom();

    @Nullable
    BlockState convertBlock(Level level, BlockPos blockPos, BlockState oldState);

    default void addBossSaveData(ValueOutput output) {
        output.storeNullable("BossName", ComponentSerialization.CODEC, this.getBossName());
        output.putBoolean("BossFight", this.isBossFight());
        if (this.getDungeon() != null) {
            output.store("Dungeon", CompoundTag.CODEC, this.getDungeon().addAdditionalSaveData());
        }
    }

    default void readBossSaveData(ValueInput input) {
        input.read("BossName", ComponentSerialization.CODEC).ifPresent(this::setBossName);
        this.setBossFight(input.getBooleanOr("BossFight", false));
        input.read("Dungeon", CompoundTag.CODEC).ifPresent(tag -> this.setDungeon(BossRoomTracker.readAdditionalSaveData(tag, this.self())));
    }

    default void writeBossSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeOptional(Optional.ofNullable(this.getBossName()), (buf, val) -> ComponentSerialization.STREAM_CODEC.encode(buffer, val));
        buffer.writeBoolean(this.isBossFight());
        buffer.writeOptional(Optional.ofNullable(this.getDungeon()), (buf, tracker) -> buf.writeNbt(tracker.addAdditionalSaveData()));
    }

    default void readBossSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.readOptional(buf -> ComponentSerialization.STREAM_CODEC.decode(buffer)).ifPresent(this::setBossName);
        this.setBossFight(buffer.readBoolean());
        buffer.readOptional(RegistryFriendlyByteBuf::readNbt).ifPresent(tag -> this.setDungeon(BossRoomTracker.readAdditionalSaveData(tag, this.self())));
    }
}
