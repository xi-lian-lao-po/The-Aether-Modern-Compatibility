// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/accessor/StoredUserListAccessor.java）
package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.server.players.StoredUserEntry;
import net.minecraft.server.players.StoredUserList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(StoredUserList.class)
public interface StoredUserListAccessor {
    @Invoker
    <K, V extends StoredUserEntry<K>> boolean callContains(K entry);
}
