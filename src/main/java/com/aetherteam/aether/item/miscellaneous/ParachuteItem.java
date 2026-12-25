// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/miscellaneous/ParachuteItem.java）
package com.aetherteam.aether.item.miscellaneous;

import com.aetherteam.aether.entity.miscellaneous.Parachute;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * 降落伞物品：空中右键展开并骑乘。
 */
public class ParachuteItem extends Item {

    protected final Supplier<? extends EntityType<? extends Parachute>> parachuteEntity;

    public ParachuteItem(Supplier<? extends EntityType<? extends Parachute>> parachuteEntity, Properties properties) {
        super(properties);
        this.parachuteEntity = parachuteEntity;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        if (!player.onGround() && !player.isInFluidType() && !player.isShiftKeyDown()) {
            Entity entity = this.getParachuteEntity().get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            if (entity instanceof Parachute parachute) {
                parachute.setPos(player.getX(), player.getY() - 1.0, player.getZ());
                parachute.setDeltaMovement(player.getDeltaMovement());
                if (player.isPassenger()) {
                    if (player.getVehicle() instanceof Parachute) {
                        player.getVehicle().ejectPassengers();
                    } else {
                        return InteractionResult.PASS;
                    }
                }
                if (!level.isClientSide()) {
                    level.addFreshEntity(parachute);
                    player.startRiding(parachute);
                    heldStack.hurtAndBreak(1, player, hand);
                }
                parachute.spawnExplosionParticle();
                player.awardStat(Stats.ITEM_USED.get(this));
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    public Supplier<? extends EntityType<? extends Parachute>> getParachuteEntity() {
        return this.parachuteEntity;
    }
}
