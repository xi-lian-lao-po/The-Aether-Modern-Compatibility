// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：data/ConfigSerializationUtil.java）
package com.aetherteam.aether.data;

import com.aetherteam.aether.AetherConfig;
import com.google.gson.JsonSyntaxException;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Arrays;
import java.util.List;

public final class ConfigSerializationUtil {

    public static String serialize(ModConfigSpec.ConfigValue<Boolean> config) {
        try {
            return config.getPath().toString();
        } catch (NullPointerException e) {
            throw new JsonSyntaxException("Error loading config entry from JSON! Maybe the config key is incorrect?");
        }
    }

    public static ModConfigSpec.ConfigValue<Boolean> deserialize(String string) {
        List<String> path = Arrays.asList(string.replace("[", "").replace("]", "").split(", "));
        ModConfigSpec.ConfigValue<Boolean> config = AetherConfig.SERVER_SPEC.getValues().get(path);
        if (config == null) {
            config = AetherConfig.COMMON_SPEC.getValues().get(path);
        }
        return config;
    }
}
