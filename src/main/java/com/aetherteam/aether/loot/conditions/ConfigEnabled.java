// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：loot/conditions/ConfigEnabled.java）
package com.aetherteam.aether.loot.conditions;

import com.aetherteam.aether.data.ConfigSerializationUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ConfigEnabled implements LootItemCondition {
    public static final MapCodec<ConfigEnabled> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(Codec.STRING.fieldOf("config").forGetter(instance -> ConfigSerializationUtil.serialize(instance.config))).apply(builder, (e) -> new ConfigEnabled(ConfigSerializationUtil.deserialize(e))));
    private final ModConfigSpec.ConfigValue<Boolean> config;

    public ConfigEnabled(ModConfigSpec.ConfigValue<Boolean> config) {
        this.config = config;
    }

    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        return this.config.get();
    }

    public static LootItemCondition.Builder isEnabled(ModConfigSpec.ConfigValue<Boolean> config) {
        return () -> new ConfigEnabled(config);
    }
}
