// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/monster/PassiveWhirlwind.java）
package com.aetherteam.aether.entity.monster;

import com.aetherteam.aether.client.particle.AetherParticleTypes;
import com.aetherteam.aether.loot.AetherLoot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.LootTable;

import javax.annotation.Nullable;

public class PassiveWhirlwind extends AbstractWhirlwind {
    public PassiveWhirlwind(EntityType<? extends PassiveWhirlwind> type, Level level) {
        super(type, level);
    }

    @Override
    @SuppressWarnings("deprecation")
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        this.setLifeLeft(this.getRandom().nextInt(512) + 512);
        return spawnData;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.getItem() instanceof DyeItem && player.isCreative()) {
            var color = itemStack.get(DataComponents.DYE);
            if (color != null) {
                this.setColorData(color.getMapColor().col);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void spawnParticles() {
        for (int i = 0; i < 2; i++) {
            double d1 = this.getX() + this.getRandom().nextDouble() * 0.25;
            double d4 = getY() + getBbHeight() + 0.125;
            double d7 = this.getZ() + this.getRandom().nextDouble() * 0.25;
            float f = this.getRandom().nextFloat() * 360;
            this.level().addParticle(AetherParticleTypes.PASSIVE_WHIRLWIND.get(), d1, d4 - 0.25, d7, -Math.sin(0.0175F * f) * 0.75, 0.125, Math.cos(0.0175F * f) * 0.75);
        }
    }

    @Override
    public ResourceKey<LootTable> getLootLocation() {
        return AetherLoot.WHIRLWIND_JUNK;
    }

    @Override
    public int getDefaultColor() {
        return 16777215;
    }
}
