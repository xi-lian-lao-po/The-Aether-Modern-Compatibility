// 天境 I 26.1.2 枚举扩展代理定义（稀有度、配方书类型、生物生成分类）
package com.aetherteam.aether;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

public class AetherEnumExtensions {
    public static final EnumProxy<Rarity> AETHER_LOOT_RARITY_PROXY = new EnumProxy<>(
            Rarity.class, -1, "aether_modern_compat:loot", ChatFormatting.GREEN
    );
}
