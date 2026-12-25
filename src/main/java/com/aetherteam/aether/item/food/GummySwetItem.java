// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/food/GummySwetItem.java）
package com.aetherteam.aether.item.food;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.miscellaneous.ConsumableItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/**
 * 橡皮史莱姆糖：根据服务端配置决定恢复满饥饿度或回满生命值。
 */
public class GummySwetItem extends Item implements ConsumableItem {
    public GummySwetItem(Item.Properties properties) {
        super(properties.rarity(AetherItems.AETHER_LOOT));
    }

    private boolean isHealingMode() {
        return AetherConfig.SERVER_SPEC.isLoaded() && AetherConfig.SERVER.healing_gummy_swets.get();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (this.isHealingMode()) {
            if (player.getHealth() < player.getMaxHealth() && !player.isCreative()) {
                player.startUsingItem(hand);
                return InteractionResult.CONSUME;
            } else {
                return InteractionResult.FAIL;
            }
        } else {
            if (player.canEat(AetherFoods.GUMMY_SWET.canAlwaysEat())) {
                player.startUsingItem(hand);
                return InteractionResult.CONSUME;
            } else {
                return InteractionResult.FAIL;
            }
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (this.isHealingMode()) {
            user.heal(user.getMaxHealth());
            this.consume(this, stack, user);
            return stack;
        } else {
            if (user instanceof Player player) {
                player.getFoodData().eat(AetherFoods.GUMMY_SWET);
            }
            level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 1.0F, 1.0F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.4F);
            this.consume(this, stack, user);
            return stack;
        }
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.EAT;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 16;
    }
}
