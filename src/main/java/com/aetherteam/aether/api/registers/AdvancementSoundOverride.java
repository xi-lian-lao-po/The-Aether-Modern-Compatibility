// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：api/registers/AdvancementSoundOverride.java）
package com.aetherteam.aether.api.registers;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Predicate;
import java.util.function.Supplier;

public record AdvancementSoundOverride(int priority, Predicate<AdvancementHolder> predicate, Supplier<SoundEvent> sound) {

    public boolean matches(AdvancementHolder advancement) {
        return this.predicate.test(advancement);
    }
}
