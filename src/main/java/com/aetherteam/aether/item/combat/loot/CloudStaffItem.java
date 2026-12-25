// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/CloudStaffItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.entity.EntityUtil;
import com.aetherteam.aether.entity.miscellaneous.CloudMinion;
import com.aetherteam.aether.item.AetherItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 云朵法杖：召唤左右云朵仆从并指挥发射冰晶。
 */
public class CloudStaffItem extends Item {
    public CloudStaffItem(Item.Properties properties) {
        super(properties.durability(60).rarity(AetherItems.AETHER_LOOT));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
        if (data.getCloudMinions().isEmpty()) {
            player.swing(hand);
            if (!level.isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    heldItem.hurtAndBreak(1, player, hand);
                }
                CloudMinion cloudMinionRight = new CloudMinion(level, player, HumanoidArm.RIGHT);
                CloudMinion cloudMinionLeft = new CloudMinion(level, player, HumanoidArm.LEFT);
                level.addFreshEntity(cloudMinionRight);
                level.addFreshEntity(cloudMinionLeft);
                data.setCloudMinions(player, cloudMinionRight, cloudMinionLeft);
            }
            this.spawnExplosionParticles(player);
        } else if (player.isShiftKeyDown()) {
            player.swing(hand);
            for (CloudMinion cloudMinion : data.getCloudMinions()) {
                cloudMinion.setLifeSpan(0);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (entity instanceof Player player) {
            var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
            if (!player.getCooldowns().isOnCooldown(stack) && data.isHitting()) {
                boolean hasMinions = false;
                for (int i = 0; i < data.getCloudMinions().size(); i++) {
                    CloudMinion cloudMinion = data.getCloudMinions().get(i);
                    if (cloudMinion != null) {
                        cloudMinion.setShouldShoot(true);
                        hasMinions = true;
                    }
                }
                if (hasMinions && !player.getAbilities().instabuild) {
                    player.getCooldowns().addCooldown(stack, AetherConfig.SERVER.cloud_staff_cooldown.get());
                }
            }
        }
        return super.onEntitySwing(stack, entity, hand);
    }

    private void spawnExplosionParticles(Player player) {
        if (player.level().isClientSide()) {
            EntityUtil.spawnSummoningExplosionParticles(player);
        }
    }

    @Override
    public boolean canDestroyBlock(ItemStack itemStack, BlockState state, Level level, BlockPos pos, LivingEntity user) {
        return !(user instanceof Player player) || !player.isCreative();
    }
}
