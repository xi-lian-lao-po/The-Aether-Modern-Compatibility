// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：world/AetherLevelData.java）
package com.aetherteam.aether.world;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;

public class AetherLevelData extends DerivedLevelData {
    private final ServerLevel level;
    private final ServerLevelData wrapped;
    private final WrappedGameRules gameRules;

    private long dayTime;

    public AetherLevelData(ServerLevel level, WorldData worldData, ServerLevelData overworldData, long dayTime) {
        super(worldData, overworldData);
        this.level = level;
        this.wrapped = overworldData;
        // 在天境维度禁用天气循环与火焰蔓延，等价旧版 RULE_WEATHER_CYCLE=false 与 RULE_DOFIRETICK=false
        this.gameRules = new WrappedGameRules(
                worldData.enabledFeatures(),
                level.getServer().getGlobalGameRules(),
                ImmutableMap.<GameRule<?>, Object>of(
                        GameRules.ADVANCE_WEATHER, Boolean.FALSE,
                        GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0
                )
        );
        this.dayTime = dayTime;
    }

    public long getOverworldDayTime() {
        return this.level.getServer().overworld().getOverworldClockTime();
    }

    public long getDayTime() {
        if (this.level.getData(AetherDataAttachments.AETHER_TIME).isTimeSynced()) {
            return this.getOverworldDayTime();
        } else {
            return this.dayTime;
        }
    }

    public void setDayTime(long time) {
        if (this.level.getData(AetherDataAttachments.AETHER_TIME).isTimeSynced()) {
            this.level.dimensionTypeRegistration().value().defaultClock().ifPresent(clock ->
                    this.level.getServer().clockManager().setTotalTicks(clock, time));
        }
        this.dayTime = time;
    }

    public void setClearWeatherTime(int time) {
        this.level.getServer().getWeatherData().setClearWeatherTime(time);
    }

    public void setRaining(boolean raining) {
        this.level.getServer().getWeatherData().setRaining(raining);
    }

    public void setRainTime(int time) {
        this.level.getServer().getWeatherData().setRainTime(time);
    }

    public void setThundering(boolean thundering) {
        this.level.getServer().getWeatherData().setThundering(thundering);
    }

    public void setThunderTime(int time) {
        this.level.getServer().getWeatherData().setThunderTime(time);
    }

    public WrappedGameRules getGameRules() {
        return this.gameRules;
    }
}
