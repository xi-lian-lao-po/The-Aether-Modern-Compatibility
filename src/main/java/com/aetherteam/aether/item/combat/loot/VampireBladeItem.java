// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/combat/loot/VampireBladeItem.java）
package com.aetherteam.aether.item.combat.loot;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.item.EquipmentUtil;
import com.aetherteam.aether.item.combat.AetherItemTiers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 吸血之刃：满蓄力攻击时为攻击者回复生命。
 */
public class VampireBladeItem extends Item {
    public VampireBladeItem(Item.Properties properties) {
        super(properties.rarity(AetherItems.AETHER_LOOT).sword(AetherItemTiers.VAMPIRE, 3.0F, -2.4F));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (EquipmentUtil.isFullStrength(attacker)) {
            if (attacker.getHealth() < attacker.getMaxHealth()) {
                if (attacker instanceof Player player) {
                    player.getData(AetherDataAttachments.AETHER_PLAYER).setVampireHealing(true);
                } else {
                    attacker.heal(1.0F);
                }
            }
        }
        super.hurtEnemy(stack, target, attacker);
    }
}
