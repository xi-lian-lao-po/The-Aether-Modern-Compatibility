// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/food/AetherFoods.java）
package com.aetherteam.aether.item.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/**
 * 天境食物属性与食用组件定义（26.1.2 FoodProperties + Consumable 拆分）。
 */
public class AetherFoods {
    public static final FoodProperties BLUE_BERRY = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties ENCHANTED_BERRY = new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build();
    public static final FoodProperties WHITE_APPLE = new FoodProperties.Builder().alwaysEdible().nutrition(0).build();
    public static final FoodProperties GUMMY_SWET = new FoodProperties.Builder().nutrition(20).saturationModifier(0.9F).build();
    public static final FoodProperties HEALING_STONE = new FoodProperties.Builder().alwaysEdible().nutrition(0).build();
    public static final FoodProperties CANDY_CANE = new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build();
    public static final FoodProperties GINGERBREAD_MAN = new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build();

    public static final Consumable FAST_FOOD = Consumables.defaultFood().consumeSeconds(0.8F).build();
    public static final Consumable HEALING_STONE_CONSUMABLE = Consumables.defaultFood()
        .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 610, 0), 1.0F))
        .build();
}
