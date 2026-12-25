// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/gloves/GlovesItem.java）
package com.aetherteam.aether.item.accessories.gloves;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.inventory.AetherAccessorySlots;
import com.aetherteam.aether.item.accessories.AccessoryItem;
import com.aetherteam.aether.item.accessories.SlotIdentifierHolder;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 手套饰品基类（支持 Curios 属性加成与材质修复/附魔值）。
 */
public class GlovesItem extends AccessoryItem implements SlotIdentifierHolder {
    public static final Identifier BASE_PUNCH_DAMAGE_ID = Identifier.fromNamespaceAndPath(Aether.MODID, "base_punch_damage");
    protected final ArmorMaterial material;
    protected final double damage;
    protected Identifier GLOVES_TEXTURE;

    public GlovesItem(ArmorMaterial material, double punchDamage, String glovesName, Holder<SoundEvent> glovesSound, Properties properties) {
        this(material, punchDamage, Identifier.fromNamespaceAndPath(Aether.MODID, glovesName), glovesSound, properties);
    }

    public GlovesItem(ArmorMaterial material, double punchDamage, Identifier glovesName, Holder<SoundEvent> glovesSound, Properties properties) {
        super(glovesSound, properties.repairable(material.repairIngredient()).enchantable(material.enchantmentValue()));
        this.material = material;
        this.damage = punchDamage;
        this.setRenderTexture(glovesName.getNamespace(), glovesName.getPath());
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, Identifier id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
        modifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(id, this.damage, AttributeModifier.Operation.ADD_VALUE));
        return modifiers;
    }

    public ArmorMaterial getMaterial() {
        return this.material;
    }

    public double getDamage() {
        return this.damage;
    }

    public void setRenderTexture(String modId, String registryName) {
        this.GLOVES_TEXTURE = Identifier.fromNamespaceAndPath(modId, "textures/models/accessory/gloves/" + registryName + "_accessory.png");
    }

    public Identifier getGlovesTexture() {
        return this.GLOVES_TEXTURE;
    }

    @Override
    public String getIdentifier() {
        return getStaticIdentifier();
    }

    public static String getStaticIdentifier() {
        return AetherAccessorySlots.getGlovesSlotType();
    }
}
