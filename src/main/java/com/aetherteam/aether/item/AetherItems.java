// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/AetherItems.java）
package com.aetherteam.aether.item;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.data.resources.registries.AetherJukeboxSongs;
import com.aetherteam.aether.data.resources.registries.AetherMoaTypes;
import com.aetherteam.aether.entity.AetherEntityTypes;
import com.aetherteam.aether.item.accessories.cape.AgilityCapeItem;
import com.aetherteam.aether.item.accessories.cape.CapeItem;
import com.aetherteam.aether.item.accessories.cape.InvisibilityCloakItem;
import com.aetherteam.aether.item.accessories.cape.ValkyrieCapeItem;
import com.aetherteam.aether.item.accessories.gloves.GlovesItem;
import com.aetherteam.aether.item.accessories.gloves.GoldGlovesItem;
import com.aetherteam.aether.item.accessories.gloves.LeatherGlovesItem;
import com.aetherteam.aether.item.accessories.gloves.ZaniteGlovesItem;
import com.aetherteam.aether.item.accessories.miscellaneous.GoldenFeatherItem;
import com.aetherteam.aether.item.accessories.miscellaneous.IronBubbleItem;
import com.aetherteam.aether.item.accessories.miscellaneous.RegenerationStoneItem;
import com.aetherteam.aether.item.accessories.miscellaneous.ShieldOfRepulsionItem;
import com.aetherteam.aether.item.accessories.pendant.IcePendantItem;
import com.aetherteam.aether.item.accessories.pendant.PendantItem;
import com.aetherteam.aether.item.accessories.pendant.ZanitePendantItem;
import com.aetherteam.aether.item.accessories.ring.IceRingItem;
import com.aetherteam.aether.item.accessories.ring.RingItem;
import com.aetherteam.aether.item.accessories.ring.ZaniteRingItem;
import com.aetherteam.aether.item.combat.AetherArmorMaterials;
import com.aetherteam.aether.item.combat.DartShooterItem;
import com.aetherteam.aether.item.combat.EnchantedDartItem;
import com.aetherteam.aether.item.combat.GoldenDartItem;
import com.aetherteam.aether.item.combat.GravititeSwordItem;
import com.aetherteam.aether.item.combat.HolystoneSwordItem;
import com.aetherteam.aether.item.combat.PoisonDartItem;
import com.aetherteam.aether.item.combat.SkyrootSwordItem;
import com.aetherteam.aether.item.combat.ZaniteSwordItem;
import com.aetherteam.aether.item.combat.loot.CandyCaneSwordItem;
import com.aetherteam.aether.item.combat.loot.CloudStaffItem;
import com.aetherteam.aether.item.combat.loot.FlamingSwordItem;
import com.aetherteam.aether.item.combat.loot.HammerOfKingbdogzItem;
import com.aetherteam.aether.item.combat.loot.HolySwordItem;
import com.aetherteam.aether.item.combat.loot.LightningKnifeItem;
import com.aetherteam.aether.item.combat.loot.LightningSwordItem;
import com.aetherteam.aether.item.combat.loot.PhoenixBowItem;
import com.aetherteam.aether.item.combat.loot.PigSlayerItem;
import com.aetherteam.aether.item.combat.loot.ValkyrieLanceItem;
import com.aetherteam.aether.item.combat.loot.VampireBladeItem;
import com.aetherteam.aether.item.components.AetherDataComponents;
import com.aetherteam.aether.item.components.DungeonKind;
import com.aetherteam.aether.item.food.AetherFoods;
import com.aetherteam.aether.item.food.GummySwetItem;
import com.aetherteam.aether.item.food.HealingStoneItem;
import com.aetherteam.aether.item.food.WhiteAppleItem;
import com.aetherteam.aether.item.materials.AmbrosiumShardItem;
import com.aetherteam.aether.item.materials.SwetBallItem;
import com.aetherteam.aether.item.miscellaneous.AetherPortalItem;
import com.aetherteam.aether.item.miscellaneous.LifeShardItem;
import com.aetherteam.aether.item.miscellaneous.LoreBookItem;
import com.aetherteam.aether.item.miscellaneous.MoaEggItem;
import com.aetherteam.aether.item.miscellaneous.ParachuteItem;
import com.aetherteam.aether.item.miscellaneous.SkyrootBoatItem;
import com.aetherteam.aether.item.miscellaneous.SliderSpawnEggItem;
import com.aetherteam.aether.item.miscellaneous.bucket.SkyrootBucketItem;
import com.aetherteam.aether.item.miscellaneous.bucket.SkyrootMilkBucketItem;
import com.aetherteam.aether.item.miscellaneous.bucket.SkyrootMobBucketItem;
import com.aetherteam.aether.item.miscellaneous.bucket.SkyrootPoisonBucketItem;
import com.aetherteam.aether.item.miscellaneous.bucket.SkyrootRemedyBucketItem;
import com.aetherteam.aether.item.miscellaneous.bucket.SkyrootSolidBucketItem;
import com.aetherteam.aether.item.tools.gravitite.GravititeAxeItem;
import com.aetherteam.aether.item.tools.gravitite.GravititeHoeItem;
import com.aetherteam.aether.item.tools.gravitite.GravititePickaxeItem;
import com.aetherteam.aether.item.tools.gravitite.GravititeShovelItem;
import com.aetherteam.aether.item.tools.holystone.HolystoneAxeItem;
import com.aetherteam.aether.item.tools.holystone.HolystoneHoeItem;
import com.aetherteam.aether.item.tools.holystone.HolystonePickaxeItem;
import com.aetherteam.aether.item.tools.holystone.HolystoneShovelItem;
import com.aetherteam.aether.item.tools.skyroot.SkyrootAxeItem;
import com.aetherteam.aether.item.tools.skyroot.SkyrootHoeItem;
import com.aetherteam.aether.item.tools.skyroot.SkyrootPickaxeItem;
import com.aetherteam.aether.item.tools.skyroot.SkyrootShovelItem;
import com.aetherteam.aether.item.tools.valkyrie.ValkyrieAxeItem;
import com.aetherteam.aether.item.tools.valkyrie.ValkyrieHoeItem;
import com.aetherteam.aether.item.tools.valkyrie.ValkyriePickaxeItem;
import com.aetherteam.aether.item.tools.valkyrie.ValkyrieShovelItem;
import com.aetherteam.aether.item.tools.zanite.ZaniteAxeItem;
import com.aetherteam.aether.item.tools.zanite.ZaniteHoeItem;
import com.aetherteam.aether.item.tools.zanite.ZanitePickaxeItem;
import com.aetherteam.aether.item.tools.zanite.ZaniteShovelItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 天境全部物品注册表（26.1.2 registerItem + Curios 规范）。
 */
public class AetherItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Aether.MODID);

    public static final Rarity AETHER_LOOT = Rarity.valueOf("AETHER_MODERN_COMPAT_LOOT");

    public static final Component BRONZE_DUNGEON_TOOLTIP = Component.translatable("aether.dungeon.bronze_dungeon").withStyle(Style.EMPTY.withItalic(true).withColor(TextColor.parseColor("#D9AB7E").result().get()));
    public static final Component SILVER_DUNGEON_TOOLTIP = Component.translatable("aether.dungeon.silver_dungeon").withStyle(Style.EMPTY.withItalic(true).withColor(TextColor.parseColor("#E0E0E0").result().get()));
    public static final Component GOLD_DUNGEON_TOOLTIP = Component.translatable("aether.dungeon.gold_dungeon").withStyle(Style.EMPTY.withItalic(true).withColor(TextColor.parseColor("#FDF55F").result().get()));

    public static final DeferredItem<Item> SKYROOT_PICKAXE = ITEMS.registerItem("skyroot_pickaxe", SkyrootPickaxeItem::new);
    public static final DeferredItem<AxeItem> SKYROOT_AXE = ITEMS.registerItem("skyroot_axe", SkyrootAxeItem::new);
    public static final DeferredItem<ShovelItem> SKYROOT_SHOVEL = ITEMS.registerItem("skyroot_shovel", SkyrootShovelItem::new);
    public static final DeferredItem<HoeItem> SKYROOT_HOE = ITEMS.registerItem("skyroot_hoe", SkyrootHoeItem::new);

    public static final DeferredItem<Item> HOLYSTONE_PICKAXE = ITEMS.registerItem("holystone_pickaxe", HolystonePickaxeItem::new);
    public static final DeferredItem<AxeItem> HOLYSTONE_AXE = ITEMS.registerItem("holystone_axe", HolystoneAxeItem::new);
    public static final DeferredItem<ShovelItem> HOLYSTONE_SHOVEL = ITEMS.registerItem("holystone_shovel", HolystoneShovelItem::new);
    public static final DeferredItem<HoeItem> HOLYSTONE_HOE = ITEMS.registerItem("holystone_hoe", HolystoneHoeItem::new);

    public static final DeferredItem<Item> ZANITE_PICKAXE = ITEMS.registerItem("zanite_pickaxe", ZanitePickaxeItem::new);
    public static final DeferredItem<AxeItem> ZANITE_AXE = ITEMS.registerItem("zanite_axe", ZaniteAxeItem::new);
    public static final DeferredItem<ShovelItem> ZANITE_SHOVEL = ITEMS.registerItem("zanite_shovel", ZaniteShovelItem::new);
    public static final DeferredItem<HoeItem> ZANITE_HOE = ITEMS.registerItem("zanite_hoe", ZaniteHoeItem::new);

    public static final DeferredItem<Item> GRAVITITE_PICKAXE = ITEMS.registerItem("gravitite_pickaxe", GravititePickaxeItem::new);
    public static final DeferredItem<AxeItem> GRAVITITE_AXE = ITEMS.registerItem("gravitite_axe", GravititeAxeItem::new);
    public static final DeferredItem<ShovelItem> GRAVITITE_SHOVEL = ITEMS.registerItem("gravitite_shovel", GravititeShovelItem::new);
    public static final DeferredItem<HoeItem> GRAVITITE_HOE = ITEMS.registerItem("gravitite_hoe", GravititeHoeItem::new);

    public static final DeferredItem<Item> VALKYRIE_PICKAXE = ITEMS.registerItem("valkyrie_pickaxe", ValkyriePickaxeItem::new);
    public static final DeferredItem<AxeItem> VALKYRIE_AXE = ITEMS.registerItem("valkyrie_axe", ValkyrieAxeItem::new);
    public static final DeferredItem<ShovelItem> VALKYRIE_SHOVEL = ITEMS.registerItem("valkyrie_shovel", ValkyrieShovelItem::new);
    public static final DeferredItem<HoeItem> VALKYRIE_HOE = ITEMS.registerItem("valkyrie_hoe", ValkyrieHoeItem::new);

    public static final DeferredItem<Item> SKYROOT_SWORD = ITEMS.registerItem("skyroot_sword", SkyrootSwordItem::new);
    public static final DeferredItem<Item> HOLYSTONE_SWORD = ITEMS.registerItem("holystone_sword", HolystoneSwordItem::new);
    public static final DeferredItem<Item> ZANITE_SWORD = ITEMS.registerItem("zanite_sword", ZaniteSwordItem::new);
    public static final DeferredItem<Item> GRAVITITE_SWORD = ITEMS.registerItem("gravitite_sword", GravititeSwordItem::new);

    public static final DeferredItem<Item> VALKYRIE_LANCE = ITEMS.registerItem("valkyrie_lance", ValkyrieLanceItem::new);

    public static final DeferredItem<Item> FLAMING_SWORD = ITEMS.registerItem("flaming_sword", FlamingSwordItem::new);
    public static final DeferredItem<Item> LIGHTNING_SWORD = ITEMS.registerItem("lightning_sword", LightningSwordItem::new);
    public static final DeferredItem<Item> HOLY_SWORD = ITEMS.registerItem("holy_sword", HolySwordItem::new);
    public static final DeferredItem<Item> VAMPIRE_BLADE = ITEMS.registerItem("vampire_blade", VampireBladeItem::new);
    public static final DeferredItem<Item> PIG_SLAYER = ITEMS.registerItem("pig_slayer", PigSlayerItem::new);
    public static final DeferredItem<Item> CANDY_CANE_SWORD = ITEMS.registerItem("candy_cane_sword", CandyCaneSwordItem::new);

    public static final DeferredItem<Item> HAMMER_OF_KINGBDOGZ = ITEMS.registerItem("hammer_of_kingbdogz", HammerOfKingbdogzItem::new);

    public static final DeferredItem<Item> LIGHTNING_KNIFE = ITEMS.registerItem("lightning_knife", LightningKnifeItem::new);

    public static final DeferredItem<Item> GOLDEN_DART = ITEMS.registerItem("golden_dart", GoldenDartItem::new);
    public static final DeferredItem<Item> POISON_DART = ITEMS.registerItem("poison_dart", PoisonDartItem::new);
    public static final DeferredItem<Item> ENCHANTED_DART = ITEMS.registerItem("enchanted_dart", props -> new EnchantedDartItem(props.rarity(Rarity.RARE)));

    public static final DeferredItem<Item> GOLDEN_DART_SHOOTER = ITEMS.registerItem("golden_dart_shooter", props -> new DartShooterItem(GOLDEN_DART, props.stacksTo(1)));
    public static final DeferredItem<Item> POISON_DART_SHOOTER = ITEMS.registerItem("poison_dart_shooter", props -> new DartShooterItem(POISON_DART, props.stacksTo(1)));
    public static final DeferredItem<Item> ENCHANTED_DART_SHOOTER = ITEMS.registerItem("enchanted_dart_shooter", props -> new DartShooterItem(ENCHANTED_DART, props.stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredItem<BowItem> PHOENIX_BOW = ITEMS.registerItem("phoenix_bow", PhoenixBowItem::new);

    public static final DeferredItem<Item> ZANITE_HELMET = ITEMS.registerItem("zanite_helmet", props -> new Item(props.humanoidArmor(AetherArmorMaterials.ZANITE, ArmorType.HELMET)));
    public static final DeferredItem<Item> ZANITE_CHESTPLATE = ITEMS.registerItem("zanite_chestplate", props -> new Item(props.humanoidArmor(AetherArmorMaterials.ZANITE, ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> ZANITE_LEGGINGS = ITEMS.registerItem("zanite_leggings", props -> new Item(props.humanoidArmor(AetherArmorMaterials.ZANITE, ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> ZANITE_BOOTS = ITEMS.registerItem("zanite_boots", props -> new Item(props.humanoidArmor(AetherArmorMaterials.ZANITE, ArmorType.BOOTS)));

    public static final DeferredItem<Item> GRAVITITE_HELMET = ITEMS.registerItem("gravitite_helmet", props -> new Item(props.humanoidArmor(AetherArmorMaterials.GRAVITITE, ArmorType.HELMET)));
    public static final DeferredItem<Item> GRAVITITE_CHESTPLATE = ITEMS.registerItem("gravitite_chestplate", props -> new Item(props.humanoidArmor(AetherArmorMaterials.GRAVITITE, ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> GRAVITITE_LEGGINGS = ITEMS.registerItem("gravitite_leggings", props -> new Item(props.humanoidArmor(AetherArmorMaterials.GRAVITITE, ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> GRAVITITE_BOOTS = ITEMS.registerItem("gravitite_boots", props -> new Item(props.humanoidArmor(AetherArmorMaterials.GRAVITITE, ArmorType.BOOTS)));

    public static final DeferredItem<Item> VALKYRIE_HELMET = ITEMS.registerItem("valkyrie_helmet", props -> new Item(props.humanoidArmor(AetherArmorMaterials.VALKYRIE, ArmorType.HELMET).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> VALKYRIE_CHESTPLATE = ITEMS.registerItem("valkyrie_chestplate", props -> new Item(props.humanoidArmor(AetherArmorMaterials.VALKYRIE, ArmorType.CHESTPLATE).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> VALKYRIE_LEGGINGS = ITEMS.registerItem("valkyrie_leggings", props -> new Item(props.humanoidArmor(AetherArmorMaterials.VALKYRIE, ArmorType.LEGGINGS).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> VALKYRIE_BOOTS = ITEMS.registerItem("valkyrie_boots", props -> new Item(props.humanoidArmor(AetherArmorMaterials.VALKYRIE, ArmorType.BOOTS).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> NEPTUNE_HELMET = ITEMS.registerItem("neptune_helmet", props -> new Item(props.humanoidArmor(AetherArmorMaterials.NEPTUNE, ArmorType.HELMET).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> NEPTUNE_CHESTPLATE = ITEMS.registerItem("neptune_chestplate", props -> new Item(props.humanoidArmor(AetherArmorMaterials.NEPTUNE, ArmorType.CHESTPLATE).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> NEPTUNE_LEGGINGS = ITEMS.registerItem("neptune_leggings", props -> new Item(props.humanoidArmor(AetherArmorMaterials.NEPTUNE, ArmorType.LEGGINGS).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> NEPTUNE_BOOTS = ITEMS.registerItem("neptune_boots", props -> new Item(props.humanoidArmor(AetherArmorMaterials.NEPTUNE, ArmorType.BOOTS).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> PHOENIX_HELMET = ITEMS.registerItem("phoenix_helmet", props -> new Item(props.humanoidArmor(AetherArmorMaterials.PHOENIX, ArmorType.HELMET).rarity(AETHER_LOOT).fireResistant()));
    public static final DeferredItem<Item> PHOENIX_CHESTPLATE = ITEMS.registerItem("phoenix_chestplate", props -> new Item(props.humanoidArmor(AetherArmorMaterials.PHOENIX, ArmorType.CHESTPLATE).rarity(AETHER_LOOT).fireResistant()));
    public static final DeferredItem<Item> PHOENIX_LEGGINGS = ITEMS.registerItem("phoenix_leggings", props -> new Item(props.humanoidArmor(AetherArmorMaterials.PHOENIX, ArmorType.LEGGINGS).rarity(AETHER_LOOT).fireResistant()));
    public static final DeferredItem<Item> PHOENIX_BOOTS = ITEMS.registerItem("phoenix_boots", props -> new Item(props.humanoidArmor(AetherArmorMaterials.PHOENIX, ArmorType.BOOTS).rarity(AETHER_LOOT).fireResistant()));

    public static final DeferredItem<Item> OBSIDIAN_HELMET = ITEMS.registerItem("obsidian_helmet", props -> new Item(props.humanoidArmor(AetherArmorMaterials.OBSIDIAN, ArmorType.HELMET).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> OBSIDIAN_CHESTPLATE = ITEMS.registerItem("obsidian_chestplate", props -> new Item(props.humanoidArmor(AetherArmorMaterials.OBSIDIAN, ArmorType.CHESTPLATE).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> OBSIDIAN_LEGGINGS = ITEMS.registerItem("obsidian_leggings", props -> new Item(props.humanoidArmor(AetherArmorMaterials.OBSIDIAN, ArmorType.LEGGINGS).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> OBSIDIAN_BOOTS = ITEMS.registerItem("obsidian_boots", props -> new Item(props.humanoidArmor(AetherArmorMaterials.OBSIDIAN, ArmorType.BOOTS).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> SENTRY_BOOTS = ITEMS.registerItem("sentry_boots", props -> new Item(props.humanoidArmor(AetherArmorMaterials.SENTRY, ArmorType.BOOTS).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> BLUE_BERRY = ITEMS.registerItem("blue_berry", props -> new Item(props.food(AetherFoods.BLUE_BERRY, AetherFoods.FAST_FOOD)));
    public static final DeferredItem<Item> ENCHANTED_BERRY = ITEMS.registerItem("enchanted_berry", props -> new Item(props.rarity(Rarity.RARE).food(AetherFoods.ENCHANTED_BERRY, AetherFoods.FAST_FOOD)));
    public static final DeferredItem<Item> WHITE_APPLE = ITEMS.registerItem("white_apple", WhiteAppleItem::new);
    public static final DeferredItem<Item> BLUE_GUMMY_SWET = ITEMS.registerItem("blue_gummy_swet", GummySwetItem::new);
    public static final DeferredItem<Item> GOLDEN_GUMMY_SWET = ITEMS.registerItem("golden_gummy_swet", GummySwetItem::new);
    public static final DeferredItem<Item> HEALING_STONE = ITEMS.registerItem("healing_stone", HealingStoneItem::new);
    public static final DeferredItem<Item> CANDY_CANE = ITEMS.registerItem("candy_cane", props -> new Item(props.food(AetherFoods.CANDY_CANE, AetherFoods.FAST_FOOD)));
    public static final DeferredItem<Item> GINGERBREAD_MAN = ITEMS.registerItem("gingerbread_man", props -> new Item(props.food(AetherFoods.GINGERBREAD_MAN, AetherFoods.FAST_FOOD)));

    public static final DeferredItem<Item> IRON_RING = ITEMS.registerItem("iron_ring", props -> new RingItem(AetherSoundEvents.ITEM_ACCESSORY_EQUIP_IRON_RING, props.stacksTo(1)));
    public static final DeferredItem<Item> GOLDEN_RING = ITEMS.registerItem("golden_ring", props -> new RingItem(AetherSoundEvents.ITEM_ACCESSORY_EQUIP_GOLD_RING, props.stacksTo(1)));
    public static final DeferredItem<Item> ZANITE_RING = ITEMS.registerItem("zanite_ring", props -> new ZaniteRingItem(props.durability(49)));
    public static final DeferredItem<Item> ICE_RING = ITEMS.registerItem("ice_ring", props -> new IceRingItem(props.durability(125)));

    public static final DeferredItem<Item> IRON_PENDANT = ITEMS.registerItem("iron_pendant", props -> new PendantItem("iron_pendant", AetherSoundEvents.ITEM_ACCESSORY_EQUIP_IRON_PENDANT, props.stacksTo(1)));
    public static final DeferredItem<Item> GOLDEN_PENDANT = ITEMS.registerItem("golden_pendant", props -> new PendantItem("golden_pendant", AetherSoundEvents.ITEM_ACCESSORY_EQUIP_GOLD_PENDANT, props.stacksTo(1)));
    public static final DeferredItem<Item> ZANITE_PENDANT = ITEMS.registerItem("zanite_pendant", props -> new ZanitePendantItem(props.durability(98)));
    public static final DeferredItem<Item> ICE_PENDANT = ITEMS.registerItem("ice_pendant", props -> new IcePendantItem(props.durability(250)));

    public static final DeferredItem<Item> LEATHER_GLOVES = ITEMS.registerItem("leather_gloves", props -> new LeatherGlovesItem(0.25, props.durability(59)));
    public static final DeferredItem<Item> CHAINMAIL_GLOVES = ITEMS.registerItem("chainmail_gloves", props -> new GlovesItem(ArmorMaterials.CHAINMAIL, 0.35, "chainmail_gloves", SoundEvents.ARMOR_EQUIP_CHAIN, props.durability(131)));
    public static final DeferredItem<Item> IRON_GLOVES = ITEMS.registerItem("iron_gloves", props -> new GlovesItem(ArmorMaterials.IRON, 0.5, "iron_gloves", SoundEvents.ARMOR_EQUIP_IRON, props.durability(250)));
    public static final DeferredItem<Item> GOLDEN_GLOVES = ITEMS.registerItem("golden_gloves", props -> new GoldGlovesItem(0.25, props.durability(32)));
    public static final DeferredItem<Item> DIAMOND_GLOVES = ITEMS.registerItem("diamond_gloves", props -> new GlovesItem(ArmorMaterials.DIAMOND, 0.75, "diamond_gloves", SoundEvents.ARMOR_EQUIP_DIAMOND, props.durability(1561)));
    public static final DeferredItem<Item> NETHERITE_GLOVES = ITEMS.registerItem("netherite_gloves", props -> new GlovesItem(ArmorMaterials.NETHERITE, 1.0, "netherite_gloves", SoundEvents.ARMOR_EQUIP_NETHERITE, props.durability(2031).fireResistant()));
    public static final DeferredItem<Item> ZANITE_GLOVES = ITEMS.registerItem("zanite_gloves", props -> new ZaniteGlovesItem(0.5, props.durability(250)));
    public static final DeferredItem<Item> GRAVITITE_GLOVES = ITEMS.registerItem("gravitite_gloves", props -> new GlovesItem(AetherArmorMaterials.GRAVITITE, 0.75, "gravitite_gloves", AetherSoundEvents.ITEM_ARMOR_EQUIP_GRAVITITE, props.durability(1561)));
    public static final DeferredItem<Item> VALKYRIE_GLOVES = ITEMS.registerItem("valkyrie_gloves", props -> new GlovesItem(AetherArmorMaterials.VALKYRIE, 1.0, "valkyrie_gloves", AetherSoundEvents.ITEM_ARMOR_EQUIP_VALKYRIE, props.stacksTo(1).rarity(AETHER_LOOT).durability(1561)));
    public static final DeferredItem<Item> NEPTUNE_GLOVES = ITEMS.registerItem("neptune_gloves", props -> new GlovesItem(AetherArmorMaterials.NEPTUNE, 0.5, "neptune_gloves", AetherSoundEvents.ITEM_ARMOR_EQUIP_NEPTUNE, props.stacksTo(1).rarity(AETHER_LOOT).durability(250)));
    public static final DeferredItem<Item> PHOENIX_GLOVES = ITEMS.registerItem("phoenix_gloves", props -> new GlovesItem(AetherArmorMaterials.PHOENIX, 1.0, "phoenix_gloves", AetherSoundEvents.ITEM_ARMOR_EQUIP_PHOENIX, props.stacksTo(1).rarity(AETHER_LOOT).fireResistant().durability(1561)));
    public static final DeferredItem<Item> OBSIDIAN_GLOVES = ITEMS.registerItem("obsidian_gloves", props -> new GlovesItem(AetherArmorMaterials.OBSIDIAN, 1.0, "obsidian_gloves", AetherSoundEvents.ITEM_ARMOR_EQUIP_OBSIDIAN, props.stacksTo(1).rarity(AETHER_LOOT).durability(2031)));

    public static final DeferredItem<Item> RED_CAPE = ITEMS.registerItem("red_cape", props -> new CapeItem("red_cape", props.stacksTo(1)));
    public static final DeferredItem<Item> BLUE_CAPE = ITEMS.registerItem("blue_cape", props -> new CapeItem("blue_cape", props.stacksTo(1)));
    public static final DeferredItem<Item> YELLOW_CAPE = ITEMS.registerItem("yellow_cape", props -> new CapeItem("yellow_cape", props.stacksTo(1)));
    public static final DeferredItem<Item> WHITE_CAPE = ITEMS.registerItem("white_cape", props -> new CapeItem("white_cape", props.stacksTo(1)));
    public static final DeferredItem<Item> AGILITY_CAPE = ITEMS.registerItem("agility_cape", props -> new AgilityCapeItem("agility_cape", props.stacksTo(1).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> SWET_CAPE = ITEMS.registerItem("swet_cape", props -> new CapeItem("swet_cape", props.stacksTo(1)));
    public static final DeferredItem<Item> INVISIBILITY_CLOAK = ITEMS.registerItem("invisibility_cloak", props -> new InvisibilityCloakItem(props.stacksTo(1).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> VALKYRIE_CAPE = ITEMS.registerItem("valkyrie_cape", props -> new ValkyrieCapeItem(props.stacksTo(1).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> GOLDEN_FEATHER = ITEMS.registerItem("golden_feather", props -> new GoldenFeatherItem(props.stacksTo(1).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> REGENERATION_STONE = ITEMS.registerItem("regeneration_stone", props -> new RegenerationStoneItem(props.stacksTo(1).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> IRON_BUBBLE = ITEMS.registerItem("iron_bubble", props -> new IronBubbleItem(props.stacksTo(1).rarity(AETHER_LOOT)));
    public static final DeferredItem<Item> SHIELD_OF_REPULSION = ITEMS.registerItem("shield_of_repulsion", props -> new ShieldOfRepulsionItem(props.durability(512).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> SKYROOT_STICK = ITEMS.registerItem("skyroot_stick", Item::new);
    public static final DeferredItem<Item> GOLDEN_AMBER = ITEMS.registerItem("golden_amber", Item::new);
    public static final DeferredItem<Item> SWET_BALL = ITEMS.registerItem("swet_ball", SwetBallItem::new);
    public static final DeferredItem<Item> AECHOR_PETAL = ITEMS.registerItem("aechor_petal", Item::new);
    public static final DeferredItem<Item> AMBROSIUM_SHARD = ITEMS.registerItem("ambrosium_shard", AmbrosiumShardItem::new);
    public static final DeferredItem<Item> ZANITE_GEMSTONE = ITEMS.registerItem("zanite_gemstone", Item::new);

    public static final DeferredItem<Item> VICTORY_MEDAL = ITEMS.registerItem("victory_medal", props -> new Item(props.stacksTo(10).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> BRONZE_DUNGEON_KEY = ITEMS.registerItem("bronze_dungeon_key", props -> new Item(props.stacksTo(1).rarity(AETHER_LOOT).fireResistant().component(AetherDataComponents.DUNGEON_KIND.get(), new DungeonKind(Identifier.fromNamespaceAndPath(Aether.MODID, "bronze")))));
    public static final DeferredItem<Item> SILVER_DUNGEON_KEY = ITEMS.registerItem("silver_dungeon_key", props -> new Item(props.stacksTo(1).rarity(AETHER_LOOT).fireResistant().component(AetherDataComponents.DUNGEON_KIND.get(), new DungeonKind(Identifier.fromNamespaceAndPath(Aether.MODID, "silver")))));
    public static final DeferredItem<Item> GOLD_DUNGEON_KEY = ITEMS.registerItem("gold_dungeon_key", props -> new Item(props.stacksTo(1).rarity(AETHER_LOOT).fireResistant().component(AetherDataComponents.DUNGEON_KIND.get(), new DungeonKind(Identifier.fromNamespaceAndPath(Aether.MODID, "gold")))));

    public static final DeferredItem<Item> MUSIC_DISC_AETHER_TUNE = ITEMS.registerItem("music_disc_aether_tune", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(AetherJukeboxSongs.AETHER_TUNE)));
    public static final DeferredItem<Item> MUSIC_DISC_ASCENDING_DAWN = ITEMS.registerItem("music_disc_ascending_dawn", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(AetherJukeboxSongs.ASCENDING_DAWN)));
    public static final DeferredItem<Item> MUSIC_DISC_CHINCHILLA = ITEMS.registerItem("music_disc_chinchilla", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(AetherJukeboxSongs.CHINCHILLA)));
    public static final DeferredItem<Item> MUSIC_DISC_HIGH = ITEMS.registerItem("music_disc_high", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(AetherJukeboxSongs.HIGH)));
    public static final DeferredItem<Item> MUSIC_DISC_KLEPTO = ITEMS.registerItem("music_disc_klepto", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(AetherJukeboxSongs.KLEPTO)));
    public static final DeferredItem<Item> MUSIC_DISC_SLIDERS_WRATH = ITEMS.registerItem("music_disc_sliders_wrath", props -> new Item(props.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(AetherJukeboxSongs.SLIDERS_WRATH)));

    public static final DeferredItem<Item> SKYROOT_BUCKET = ITEMS.registerItem("skyroot_bucket", props -> new SkyrootBucketItem(Fluids.EMPTY, props.stacksTo(16)));
    public static final DeferredItem<Item> SKYROOT_WATER_BUCKET = ITEMS.registerItem("skyroot_water_bucket", props -> new SkyrootBucketItem(Fluids.WATER, props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1)));
    public static final DeferredItem<Item> SKYROOT_POISON_BUCKET = ITEMS.registerItem("skyroot_poison_bucket", props -> new SkyrootPoisonBucketItem(props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1)));
    public static final DeferredItem<Item> SKYROOT_REMEDY_BUCKET = ITEMS.registerItem("skyroot_remedy_bucket", props -> new SkyrootRemedyBucketItem(props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> SKYROOT_MILK_BUCKET = ITEMS.registerItem("skyroot_milk_bucket", props -> new SkyrootMilkBucketItem(props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1)));
    public static final DeferredItem<Item> SKYROOT_POWDER_SNOW_BUCKET = ITEMS.registerItem("skyroot_powder_snow_bucket", props -> new SkyrootSolidBucketItem(Blocks.POWDER_SNOW, SoundEvents.BUCKET_EMPTY_POWDER_SNOW, props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1)));
    public static final DeferredItem<Item> SKYROOT_COD_BUCKET = ITEMS.registerItem("skyroot_cod_bucket", props -> new SkyrootMobBucketItem(EntityType.COD, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)));
    public static final DeferredItem<Item> SKYROOT_SALMON_BUCKET = ITEMS.registerItem("skyroot_salmon_bucket", props -> new SkyrootMobBucketItem(EntityType.SALMON, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)));
    public static final DeferredItem<Item> SKYROOT_PUFFERFISH_BUCKET = ITEMS.registerItem("skyroot_pufferfish_bucket", props -> new SkyrootMobBucketItem(EntityType.PUFFERFISH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)));
    public static final DeferredItem<Item> SKYROOT_TROPICAL_FISH_BUCKET = ITEMS.registerItem("skyroot_tropical_fish_bucket", props -> new SkyrootMobBucketItem(EntityType.TROPICAL_FISH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)));
    public static final DeferredItem<Item> SKYROOT_AXOLOTL_BUCKET = ITEMS.registerItem("skyroot_axolotl_bucket", props -> new SkyrootMobBucketItem(EntityType.AXOLOTL, Fluids.WATER, SoundEvents.BUCKET_EMPTY_AXOLOTL, props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)));
    public static final DeferredItem<Item> SKYROOT_TADPOLE_BUCKET = ITEMS.registerItem("skyroot_tadpole_bucket", props -> new SkyrootMobBucketItem(EntityType.TADPOLE, Fluids.WATER, SoundEvents.BUCKET_EMPTY_TADPOLE, props.craftRemainder(SKYROOT_BUCKET.get()).stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)));

    public static final DeferredItem<Item> SKYROOT_BOAT = ITEMS.registerItem("skyroot_boat", props -> new SkyrootBoatItem(false, props.stacksTo(1)));
    public static final DeferredItem<Item> SKYROOT_CHEST_BOAT = ITEMS.registerItem("skyroot_chest_boat", props -> new SkyrootBoatItem(true, props.stacksTo(1)));

    public static final DeferredItem<Item> COLD_PARACHUTE = ITEMS.registerItem("cold_parachute", props -> new ParachuteItem(AetherEntityTypes.COLD_PARACHUTE, props.durability(1)));
    public static final DeferredItem<Item> GOLDEN_PARACHUTE = ITEMS.registerItem("golden_parachute", props -> new ParachuteItem(AetherEntityTypes.GOLDEN_PARACHUTE, props.durability(20)));

    public static final DeferredItem<Item> BLUE_MOA_EGG = ITEMS.registerItem("blue_moa_egg", props -> new MoaEggItem(AetherMoaTypes.BLUE, 0x7777FF, props));
    public static final DeferredItem<Item> WHITE_MOA_EGG = ITEMS.registerItem("white_moa_egg", props -> new MoaEggItem(AetherMoaTypes.WHITE, 0xFFFFFF, props));
    public static final DeferredItem<Item> BLACK_MOA_EGG = ITEMS.registerItem("black_moa_egg", props -> new MoaEggItem(AetherMoaTypes.BLACK, 0x222222, props));

    public static final DeferredItem<Item> NATURE_STAFF = ITEMS.registerItem("nature_staff", props -> new Item(props.durability(100)));
    public static final DeferredItem<Item> CLOUD_STAFF = ITEMS.registerItem("cloud_staff", CloudStaffItem::new);

    public static final DeferredItem<Item> LIFE_SHARD = ITEMS.registerItem("life_shard", props -> new LifeShardItem(props.stacksTo(1).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> BOOK_OF_LORE = ITEMS.registerItem("book_of_lore", props -> new LoreBookItem(props.stacksTo(1).rarity(AETHER_LOOT)));

    public static final DeferredItem<Item> AETHER_PORTAL_FRAME = ITEMS.registerItem("aether_portal_frame", props -> new AetherPortalItem(props.stacksTo(1)));

    public static final DeferredItem<SpawnEggItem> AECHOR_PLANT_SPAWN_EGG = ITEMS.registerItem("aechor_plant_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.AECHOR_PLANT.get())));
    public static final DeferredItem<SpawnEggItem> AERBUNNY_SPAWN_EGG = ITEMS.registerItem("aerbunny_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.AERBUNNY.get())));
    public static final DeferredItem<SpawnEggItem> AERWHALE_SPAWN_EGG = ITEMS.registerItem("aerwhale_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.AERWHALE.get())));
    public static final DeferredItem<SpawnEggItem> COCKATRICE_SPAWN_EGG = ITEMS.registerItem("cockatrice_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.COCKATRICE.get())));
    public static final DeferredItem<SpawnEggItem> FIRE_MINION_SPAWN_EGG = ITEMS.registerItem("fire_minion_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.FIRE_MINION.get())));
    public static final DeferredItem<SpawnEggItem> FLYING_COW_SPAWN_EGG = ITEMS.registerItem("flying_cow_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.FLYING_COW.get())));
    public static final DeferredItem<SpawnEggItem> MIMIC_SPAWN_EGG = ITEMS.registerItem("mimic_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.MIMIC.get())));
    public static final DeferredItem<SpawnEggItem> MOA_SPAWN_EGG = ITEMS.registerItem("moa_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.MOA.get())));
    public static final DeferredItem<SpawnEggItem> PHYG_SPAWN_EGG = ITEMS.registerItem("phyg_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.PHYG.get())));
    public static final DeferredItem<SpawnEggItem> SENTRY_SPAWN_EGG = ITEMS.registerItem("sentry_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.SENTRY.get())));
    public static final DeferredItem<SpawnEggItem> SHEEPUFF_SPAWN_EGG = ITEMS.registerItem("sheepuff_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.SHEEPUFF.get())));
    public static final DeferredItem<SpawnEggItem> BLUE_SWET_SPAWN_EGG = ITEMS.registerItem("blue_swet_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.BLUE_SWET.get())));
    public static final DeferredItem<SpawnEggItem> GOLDEN_SWET_SPAWN_EGG = ITEMS.registerItem("golden_swet_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.GOLDEN_SWET.get())));
    public static final DeferredItem<SpawnEggItem> WHIRLWIND_SPAWN_EGG = ITEMS.registerItem("whirlwind_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.WHIRLWIND.get())));
    public static final DeferredItem<SpawnEggItem> EVIL_WHIRLWIND_SPAWN_EGG = ITEMS.registerItem("evil_whirlwind_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.EVIL_WHIRLWIND.get())));
    public static final DeferredItem<SpawnEggItem> VALKYRIE_SPAWN_EGG = ITEMS.registerItem("valkyrie_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.VALKYRIE.get())));
    public static final DeferredItem<SpawnEggItem> VALKYRIE_QUEEN_SPAWN_EGG = ITEMS.registerItem("valkyrie_queen_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.VALKYRIE_QUEEN.get())));
    public static final DeferredItem<SpawnEggItem> SLIDER_SPAWN_EGG = ITEMS.registerItem("slider_spawn_egg", props -> new SliderSpawnEggItem(props.spawnEgg(AetherEntityTypes.SLIDER.get())));
    public static final DeferredItem<SpawnEggItem> SUN_SPIRIT_SPAWN_EGG = ITEMS.registerItem("sun_spirit_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.SUN_SPIRIT.get())));
    public static final DeferredItem<SpawnEggItem> ZEPHYR_SPAWN_EGG = ITEMS.registerItem("zephyr_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(AetherEntityTypes.ZEPHYR.get())));

    public static ItemStack SWET_BANNER = null;

    /**
     * 将全部天境饰品显式注册到 Curios API。
     */
    public static void registerAccessories() {
        registerCurio(IRON_RING.get());
        registerCurio(GOLDEN_RING.get());
        registerCurio(ZANITE_RING.get());
        registerCurio(ICE_RING.get());

        registerCurio(IRON_PENDANT.get());
        registerCurio(GOLDEN_PENDANT.get());
        registerCurio(ZANITE_PENDANT.get());
        registerCurio(ICE_PENDANT.get());

        registerCurio(LEATHER_GLOVES.get());
        registerCurio(CHAINMAIL_GLOVES.get());
        registerCurio(IRON_GLOVES.get());
        registerCurio(GOLDEN_GLOVES.get());
        registerCurio(DIAMOND_GLOVES.get());
        registerCurio(NETHERITE_GLOVES.get());
        registerCurio(ZANITE_GLOVES.get());
        registerCurio(GRAVITITE_GLOVES.get());
        registerCurio(VALKYRIE_GLOVES.get());
        registerCurio(NEPTUNE_GLOVES.get());
        registerCurio(PHOENIX_GLOVES.get());
        registerCurio(OBSIDIAN_GLOVES.get());

        registerCurio(RED_CAPE.get());
        registerCurio(BLUE_CAPE.get());
        registerCurio(YELLOW_CAPE.get());
        registerCurio(WHITE_CAPE.get());
        registerCurio(AGILITY_CAPE.get());
        registerCurio(SWET_CAPE.get());
        registerCurio(INVISIBILITY_CLOAK.get());
        registerCurio(VALKYRIE_CAPE.get());

        registerCurio(GOLDEN_FEATHER.get());
        registerCurio(REGENERATION_STONE.get());
        registerCurio(IRON_BUBBLE.get());
        registerCurio(SHIELD_OF_REPULSION.get());
    }

    private static void registerCurio(Item item) {
        if (item instanceof ICurioItem curioItem) {
            CuriosApi.registerCurio(item, curioItem);
        }
    }

    public static void setupBucketReplacements() {
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.WATER_BUCKET, AetherItems.SKYROOT_WATER_BUCKET);
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.POWDER_SNOW_BUCKET, AetherItems.SKYROOT_POWDER_SNOW_BUCKET);
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.COD_BUCKET, AetherItems.SKYROOT_COD_BUCKET);
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.SALMON_BUCKET, AetherItems.SKYROOT_SALMON_BUCKET);
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.PUFFERFISH_BUCKET, AetherItems.SKYROOT_PUFFERFISH_BUCKET);
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.TROPICAL_FISH_BUCKET, AetherItems.SKYROOT_TROPICAL_FISH_BUCKET);
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.AXOLOTL_BUCKET, AetherItems.SKYROOT_AXOLOTL_BUCKET);
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.TADPOLE_BUCKET, AetherItems.SKYROOT_TADPOLE_BUCKET);
        SkyrootBucketItem.REPLACEMENTS.put(() -> Items.MILK_BUCKET, AetherItems.SKYROOT_MILK_BUCKET);
    }

    public static ItemStack createSwetBannerItemStack(HolderGetter<BannerPattern> patternRegistry) {
        if (SWET_BANNER == null) {
            ItemStack bannerStack = new ItemStack(Items.BLACK_BANNER);
            BannerPatternLayers layers = new BannerPatternLayers.Builder()
                .add(patternRegistry.getOrThrow(BannerPatterns.STRIPE_DOWNLEFT), DyeColor.CYAN)
                .add(patternRegistry.getOrThrow(BannerPatterns.STRIPE_BOTTOM), DyeColor.CYAN)
                .add(patternRegistry.getOrThrow(BannerPatterns.STRIPE_LEFT), DyeColor.CYAN)
                .add(patternRegistry.getOrThrow(BannerPatterns.HALF_HORIZONTAL), DyeColor.BLACK)
                .add(patternRegistry.getOrThrow(BannerPatterns.STRAIGHT_CROSS), DyeColor.CYAN)
                .add(patternRegistry.getOrThrow(BannerPatterns.BORDER), DyeColor.WHITE)
                .add(patternRegistry.getOrThrow(BannerPatterns.GRADIENT_UP), DyeColor.LIGHT_BLUE)
                .add(patternRegistry.getOrThrow(BannerPatterns.GRADIENT), DyeColor.LIGHT_BLUE)
                .build();
            bannerStack.set(DataComponents.BANNER_PATTERNS, layers);
            bannerStack.set(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.BANNER_PATTERNS, true));
            bannerStack.set(DataComponents.ITEM_NAME, Component.translatable("aether.block.aether.swet_banner").withStyle(ChatFormatting.GOLD));
            SWET_BANNER = bannerStack;
        }
        return SWET_BANNER;
    }
}
