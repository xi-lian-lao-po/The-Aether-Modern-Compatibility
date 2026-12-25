// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/food/WhiteAppleItem.java）
package com.aetherteam.aether.item.food;

import com.aetherteam.aether.effect.AetherEffects;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 白苹果：食用后赋予解毒（Remedy）效果。
 */
public class WhiteAppleItem extends Item {
    public WhiteAppleItem(Item.Properties properties) {
        super(properties.food(AetherFoods.WHITE_APPLE, AetherFoods.FAST_FOOD));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide()) {
            user.addEffect(new MobEffectInstance(AetherEffects.REMEDY, 300, 0, false, false, true));
        }
        if (user instanceof Player player) {
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
                serverPlayer.awardStat(Stats.ITEM_USED.get(this));
            }
        }
        return super.finishUsingItem(stack, level, user);
    }
}
