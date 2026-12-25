// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/gloves/ZaniteGlovesItem.java）
package com.aetherteam.aether.item.accessories.gloves;

import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.item.combat.AetherArmorMaterials;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 紫晶手套：随耐久损耗提高近战伤害加成。
 */
public class ZaniteGlovesItem extends GlovesItem {
    public ZaniteGlovesItem(double punchDamage, Properties properties) {
        super(AetherArmorMaterials.ZANITE, punchDamage, "zanite_gloves", AetherSoundEvents.ITEM_ARMOR_EQUIP_ZANITE, properties);
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, Identifier id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
        modifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(id, this.calculateIncrease(stack), AttributeModifier.Operation.ADD_VALUE));
        return modifiers;
    }

    private float calculateIncrease(ItemStack stack) {
        int maxDurability = stack.getMaxDamage();
        int currentDurability = maxDurability - stack.getDamageValue();
        if (currentDurability >= maxDurability - (int) (maxDurability / 4.0)) {
            return 0.25F;
        } else if (currentDurability >= maxDurability - (int) (maxDurability / 1.5)) {
            return 0.5F;
        } else {
            return 0.75F;
        }
    }
}
