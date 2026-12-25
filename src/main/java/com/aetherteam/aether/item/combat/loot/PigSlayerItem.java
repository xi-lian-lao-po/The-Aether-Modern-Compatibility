// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/PigSlayerItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import com.aetherteam.aether.item.combat.AetherItemTiers;
import com.aetherteam.aether.mixin.mixins.common.accessor.ZombifiedPiglinAccessor;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 屠猪剑：对猪类生物造成巨额额外伤害并触发火焰粒子。
 */
public class PigSlayerItem extends Item {
    public PigSlayerItem(Item.Properties properties) {
        super(properties.rarity(AetherItems.AETHER_LOOT).sword(AetherItemTiers.PIG_SLAYER, 3.0F, -2.4F));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (EquipmentUtil.isFullStrength(attacker)) {
            if (target.getType().builtInRegistryHolder().is(AetherTags.Entities.PIGS)) {
                if (target instanceof ZombifiedPiglin zombifiedPiglin) {
                    if (!(attacker instanceof Player player) || !player.isCreative()) {
                        ZombifiedPiglinAccessor zombifiedPiglinAccessor = (ZombifiedPiglinAccessor) zombifiedPiglin;
                        zombifiedPiglin.setTarget(attacker);
                        zombifiedPiglinAccessor.callAlertOthers();
                    }
                }
                if (target.level() instanceof ServerLevel level) {
                    for (int i = 0; i < 20; i++) {
                        double d0 = level.getRandom().nextGaussian() * 0.02;
                        double d1 = level.getRandom().nextGaussian() * 0.02;
                        double d2 = level.getRandom().nextGaussian() * 0.02;
                        double d3 = 5.0;
                        double x = target.getX() + (level.getRandom().nextFloat() * target.getBbWidth() * 2.0) - target.getBbWidth() - d0 * d3;
                        double y = target.getY() + (level.getRandom().nextFloat() * target.getBbHeight()) - d1 * d3;
                        double z = target.getZ() + (level.getRandom().nextFloat() * target.getBbWidth() * 2.0) - target.getBbWidth() - d2 * d3;
                        level.sendParticles(ParticleTypes.FLAME, x, y, z, 1, d0, d1, d2, 0.0);
                    }
                }
            }
        }
        super.hurtEnemy(stack, target, attacker);
    }

    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        DamageSource damageSource = event.getSource();
        float damage = event.getNewDamage();
        if (canPerformAbility(target, damageSource)) {
            event.setNewDamage(damage + 16.0F);
        }
    }

    private static boolean canPerformAbility(LivingEntity target, DamageSource source) {
        if (source.getDirectEntity() instanceof LivingEntity attacker) {
            if (EquipmentUtil.isFullStrength(attacker)) {
                if (target.getType().builtInRegistryHolder().is(AetherTags.Entities.PIGS)) {
                    return attacker.getMainHandItem().is(AetherItems.PIG_SLAYER.get());
                }
            }
        }
        return false;
    }
}
