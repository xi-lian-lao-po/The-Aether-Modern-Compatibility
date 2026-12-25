// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/miscellaneous/LifeShardItem.java）
package com.aetherteam.aether.item.miscellaneous;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 生命碎片：永久增加最大生命上限（受配置上限限制）。
 */
public class LifeShardItem extends Item implements ConsumableItem {
    public LifeShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        if (!player.isCreative()) {
            var aetherPlayer = player.getData(AetherDataAttachments.AETHER_PLAYER);
            if (aetherPlayer.getLifeShardCount() < aetherPlayer.getLifeShardLimit()) {
                player.swing(hand);
                if (!level.isClientSide()) {
                    this.consume(this, heldStack, player);
                    aetherPlayer.setSynched(player.getId(), INBTSynchable.Direction.CLIENT, "setLifeShardCount", aetherPlayer.getLifeShardCount() + 1);
                    return InteractionResult.CONSUME;
                } else {
                    return InteractionResult.SUCCESS;
                }
            } else if (aetherPlayer.getLifeShardCount() >= aetherPlayer.getLifeShardLimit()) {
                player.sendOverlayMessage(Component.translatable("aether.life_shard_limit", aetherPlayer.getLifeShardLimit()));
            }
        }

        return InteractionResult.PASS;
    }
}
