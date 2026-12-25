// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：api/registers/MoaType.java）
package com.aetherteam.aether.api.registers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.Optional;

/**
 * 恐鸟品种数据包定义（26.1.2 动态注册表解析阶段改用 ItemStackTemplate 避免过早访问未绑定物品组件）。
 */
public record MoaType(ItemStackTemplate eggTemplate, int maxJumps, float speed, int spawnChance, Identifier moaTexture, Identifier saddleTexture, Optional<Identifier> jumpsTexture) {
    public static final Codec<MoaType> CODEC =
        RecordCodecBuilder.create(in -> in.group(
            ItemStackTemplate.CODEC.fieldOf("egg").forGetter(MoaType::eggTemplate),
            Codec.INT.fieldOf("max_jumps").forGetter(MoaType::maxJumps),
            Codec.FLOAT.fieldOf("speed").forGetter(MoaType::speed),
            Codec.INT.fieldOf("spawn_chance").forGetter(MoaType::spawnChance),
            Identifier.CODEC.fieldOf("moa_texture").forGetter(MoaType::moaTexture),
            Identifier.CODEC.fieldOf("saddle_texture").forGetter(MoaType::saddleTexture),
            Identifier.CODEC.optionalFieldOf("jumps_texture").forGetter(MoaType::jumpsTexture)
        ).apply(in, MoaType::new));

    public ItemStack egg() {
        return this.eggTemplate.create();
    }
}
