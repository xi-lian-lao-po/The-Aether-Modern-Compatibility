// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：attachment/AetherTimeAttachment.java）
package com.aetherteam.aether.attachment;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.network.packet.AetherTimeSyncPacket;
import com.aetherteam.aether.world.AetherLevelData;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import com.aetherteam.aether.compat.nitrogen.network.packet.SyncPacket;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.SharedConstants;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.tuple.Triple;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class AetherTimeAttachment implements INBTSynchable {
    private static int ticksPerDayMultiplier = -1;
    private long dayTime = -1;
    private boolean isEternalDay = true;
    private boolean shouldWait = false;

    private final Map<String, Triple<Type, Consumer<Object>, Supplier<Object>>> synchableFunctions = Map.ofEntries(
            Map.entry("setEternalDay", Triple.of(Type.BOOLEAN, (object) -> this.setEternalDay((boolean) object), this::isEternalDay)),
            Map.entry("setShouldWait", Triple.of(Type.BOOLEAN, (object) -> this.setShouldWait((boolean) object), this::getShouldWait))
    );

    public static final MapCodec<AetherTimeAttachment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.LONG.fieldOf("day_time").forGetter(AetherTimeAttachment::getDayTime),
            Codec.BOOL.fieldOf("eternal_day").forGetter(AetherTimeAttachment::isEternalDay),
            Codec.BOOL.fieldOf("should_wait").forGetter(AetherTimeAttachment::getShouldWait)
    ).apply(instance, AetherTimeAttachment::new));

    protected AetherTimeAttachment() {

    }

    private AetherTimeAttachment(long time, boolean eternalDay, boolean shouldWait) {
        this.setDayTime(time);
        this.setEternalDay(eternalDay);
        this.setShouldWait(shouldWait);
    }

    @Override
    public Map<String, Triple<Type, Consumer<Object>, Supplier<Object>>> getSynchableFunctions() {
        return this.synchableFunctions;
    }

    public long tickTime(Level level) {
        long dayTime = level.getOverworldClockTime();
        if (this.getDayTime() == -1 && !AetherConfig.SERVER.disable_eternal_day.get()) {
            dayTime = getTicksPerDay() / 4;
        }
        dayTime = this.configsChanged(dayTime);
        if (!this.isTimeSynced()) {
            if (this.isEternalDay() || this.getShouldWait()) {
                if (dayTime != getTicksPerDay() / 4) {
                    long tempTime = dayTime % (long) getTicksPerDay();
                    if (tempTime > getTicksPerDay() * 0.75) {
                        tempTime -= getTicksPerDay();
                    }
                    long target = Mth.clamp((getTicksPerDay() / 4) - tempTime, -10, 10);
                    dayTime += target;
                }
                if (!level.isClientSide() && level.getLevelData() instanceof AetherLevelData aetherLevelData) {
                    if (AetherConfig.SERVER.sync_aether_time.get()) {
                        if (aetherLevelData.getOverworldDayTime() == aetherLevelData.getDayTime()) {
                            this.setSynched(-1, Direction.DIMENSION, "setShouldWait", false, level);
                        }
                    } else if (this.getShouldWait()) {
                        this.setSynched(-1, Direction.DIMENSION, "setShouldWait", false, level);
                    }
                }
            } else {
                dayTime++;
            }
        }
        this.setDayTime(dayTime);
        return dayTime;
    }

    private long configsChanged(long time) {
        int multiplier = configMultiplier();
        if (ticksPerDayMultiplier != multiplier) {
            ticksPerDayMultiplier = multiplier;
        }
        return time;
    }

    public void updateEternalDay(Level level) {
        this.setSynched(-1, Direction.DIMENSION, "setEternalDay", this.isEternalDay, level);
    }

    public void updateEternalDay(ServerPlayer player) {
        this.setSynched(player.getId(), Direction.PLAYER, "setEternalDay", this.isEternalDay, player);
    }

    public void setDayTime(long time) {
        this.dayTime = time;
    }

    public long getDayTime() {
        return this.dayTime;
    }

    public void setEternalDay(boolean isEternalDay) {
        this.isEternalDay = isEternalDay;
    }

    public boolean isEternalDay() {
        return this.isEternalDay;
    }

    public void setShouldWait(boolean shouldWait) {
        this.shouldWait = shouldWait;
    }

    public boolean getShouldWait() {
        return this.shouldWait;
    }

    public boolean isTimeSynced() {
        return AetherConfig.SERVER.sync_aether_time.get() && !this.isEternalDay() && !this.getShouldWait();
    }

    @Override
    public SyncPacket getSyncPacket(int entityID, String key, Type type, Object value) {
        return new AetherTimeSyncPacket(key, type, value);
    }

    public static int getTicksPerDayMultiplier() {
        if (ticksPerDayMultiplier < 0) {
            ticksPerDayMultiplier = AetherConfig.SERVER.normal_length_aether_time.get() || AetherConfig.SERVER.sync_aether_time.get() ? 1 : 3;
        }
        return ticksPerDayMultiplier;
    }

    public static int getTicksPerDay() {
        return SharedConstants.TICKS_PER_GAME_DAY * getTicksPerDayMultiplier();
    }

    public static int configMultiplier() {
        return AetherConfig.SERVER.normal_length_aether_time.get() || AetherConfig.SERVER.sync_aether_time.get() ? 1 : 3;
    }
}
