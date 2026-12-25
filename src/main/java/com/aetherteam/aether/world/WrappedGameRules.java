// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：world/WrappedGameRules.java）
package com.aetherteam.aether.world;

import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.Map;
import java.util.Set;

public class WrappedGameRules extends GameRules {
    private final GameRules gameRules;
    private final Map<GameRule<?>, Object> overrides;

    public WrappedGameRules(FeatureFlagSet enabledFeatures, GameRules gameRules, Set<GameRule<Boolean>> keys) {
        super(enabledFeatures);
        this.gameRules = gameRules;
        java.util.HashMap<GameRule<?>, Object> map = new java.util.HashMap<>();
        for (GameRule<Boolean> key : keys) {
            map.put(key, Boolean.FALSE);
        }
        this.overrides = Map.copyOf(map);
    }

    public WrappedGameRules(FeatureFlagSet enabledFeatures, GameRules gameRules, Map<GameRule<?>, Object> overrides) {
        super(enabledFeatures);
        this.gameRules = gameRules;
        this.overrides = Map.copyOf(overrides);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T get(GameRule<T> gameRule) {
        if (this.overrides.containsKey(gameRule)) {
            return (T) this.overrides.get(gameRule);
        }
        return this.gameRules.get(gameRule);
    }
}
