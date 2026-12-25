// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/HammerOfKingbdogzItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.entity.projectile.weapon.HammerProjectile;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.combat.AetherItemTiers;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

/**
 * 雷神之锤：发射震荡波弹射物，命名 "hammer of jeb" 切换彩蛋模式。
 */
public class HammerOfKingbdogzItem extends Item implements ProjectileItem {
    public HammerOfKingbdogzItem(Item.Properties properties) {
        super(properties.rarity(AetherItems.AETHER_LOOT).sword(AetherItemTiers.HAMMER_OF_KINGBDOGZ, 3.0F, -2.4F));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (!player.getAbilities().instabuild) {
                player.getCooldowns().addCooldown(heldStack, AetherConfig.SERVER.hammer_of_kingbdogz_cooldown.get());
                heldStack.hurtAndBreak(1, player, hand);
            }
            HammerProjectile hammerProjectile = new HammerProjectile(player, level);
            hammerProjectile.shoot(player.getXRot(), player.getYRot(), 3.0F, 1.0F);
            if (heldStack.getHoverName().getString().equalsIgnoreCase("hammer of jeb")) {
                hammerProjectile.setIsJeb(true);
            }
            level.addFreshEntity(hammerProjectile);
        }
        level.playLocalSound(player.getX(), player.getY(), player.getZ(), AetherSoundEvents.ITEM_HAMMER_OF_KINGBDOGZ_SHOOT.get(), SoundSource.PLAYERS, 1.0F, 1.0F / (player.getRandom().nextFloat() * 0.4F + 0.8F), false);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        HammerProjectile hammerProjectile = new HammerProjectile(level);
        hammerProjectile.setPos(pos.x(), pos.y(), pos.z());
        if (stack.getHoverName().getString().equalsIgnoreCase("hammer of jeb")) {
            hammerProjectile.setIsJeb(true);
        }
        return hammerProjectile;
    }

    @Override
    public DispenseConfig createDispenseConfig() {
        return DispenseConfig.builder().uncertainty(1.0F).build();
    }
}
