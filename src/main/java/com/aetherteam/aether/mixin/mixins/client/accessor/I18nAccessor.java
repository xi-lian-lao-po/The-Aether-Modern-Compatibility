// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/client/accessor/I18nAccessor.java）
package com.aetherteam.aether.mixin.mixins.client.accessor;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(I18n.class)
public interface I18nAccessor {
    @Accessor("language")
    static Language aether$getLanguage() {
        throw new AssertionError();
    }
}
