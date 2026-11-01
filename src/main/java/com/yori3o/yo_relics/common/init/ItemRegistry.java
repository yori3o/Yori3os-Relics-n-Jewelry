package com.yori3o.yo_relics.common.init;

import com.yori3o.yo_relics.common.YoRelics;
import com.yori3o.yo_relics.common.accessory.ConfiguredRelicItem;
import com.yori3o.yo_relics.common.item.*;
import com.yori3o.yo_relics.common.item.type.SpellbookItem;
import com.yori3o.yo_relics.impl.PlatformUtil;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
//? if >=26.1 {
import net.minecraft.world.item.equipment.ArmorType;
import com.yori3o.yo_relics.common.item.armor.ArmorTier;
//? }

public class ItemRegistry {

    public static final java.util.function.Supplier<Item> NETHERITE_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "netherite_ring"),
            () -> new ConfiguredRelicItem(properties("netherite_ring")
            .stacksTo(1), RelicDefinitions.NETHERITE_RING)
    );
    public static final java.util.function.Supplier<Item> EMERALD_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "emerald_ring"),
            () -> new ConfiguredRelicItem(properties("emerald_ring")
            .stacksTo(1), RelicDefinitions.EMERALD_RING)
    );
    public static final java.util.function.Supplier<Item> DIAMOND_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "diamond_ring"),
            () -> new ConfiguredRelicItem(properties("diamond_ring")
            .stacksTo(1), RelicDefinitions.DIAMOND_RING)
    );
    public static final java.util.function.Supplier<Item> AMETHYST_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "amethyst_ring"),
            () -> new ConfiguredRelicItem(properties("amethyst_ring")
            .stacksTo(1), RelicDefinitions.AMETHYST_RING)
    );
    public static final java.util.function.Supplier<Item> QUARTZ_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "quartz_ring"),
            () -> new ConfiguredRelicItem(properties("quartz_ring")
            .stacksTo(1), RelicDefinitions.QUARTZ_RING)
    );

    public static final java.util.function.Supplier<Item> GOLDEN_AGLET =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "golden_aglet"),
            () -> new ConfiguredRelicItem(properties("golden_aglet")
            .stacksTo(1), RelicDefinitions.GOLDEN_AGLET)
    );
    public static final java.util.function.Supplier<Item> AMETHYST_AGLET =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "amethyst_aglet"),
            () -> new ConfiguredRelicItem(properties("amethyst_aglet")
            .stacksTo(1), RelicDefinitions.AMETHYST_AGLET)
    );

    public static final java.util.function.Supplier<Item> FROSTY_SHIELD =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "frosty_shield"),
            () -> new FrostyShield(properties("frosty_shield")
                .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final java.util.function.Supplier<Item> NETHERITE_SHIELD =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "netherite_shield"),
            () -> new ConfiguredRelicItem(properties("netherite_shield")
            .stacksTo(1).rarity(Rarity.RARE).fireResistant(), RelicDefinitions.NETHERITE_SHIELD)
    );
    public static final java.util.function.Supplier<Item> DISTORTED_SHIELD =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "distorted_shield"),
            () -> new DistortedShield(properties("distorted_shield")
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final java.util.function.Supplier<Item> SUN_AMULET =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "sun_amulet"),
            () -> new SunAmulet(properties("sun_amulet")
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final java.util.function.Supplier<Item> WITCH_VIAL =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "witch_vial"),
            () -> new WitchVial(properties("witch_vial")
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final java.util.function.Supplier<Item> VOID_AMULET =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "void_amulet"),
            () -> new VoidAmulet(properties("void_amulet")
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final java.util.function.Supplier<Item> FALLEN_ARCHER_QUIVER =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "fallen_archer_quiver"),
            () -> new FallenArcherQuiver(properties("fallen_archer_quiver")
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final java.util.function.Supplier<Item> WATER_WALKING_BOOTS =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "water_walking_boots"),
            () -> new WaterWalkingBoots(properties("water_walking_boots")
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final java.util.function.Supplier<Item> CELESTIAL_AEGIS =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "celestial_aegis"),
            () -> new CelestialAegis(properties("celestial_aegis")
            .stacksTo(1).rarity(Rarity.EPIC).fireResistant())
    );
    public static final java.util.function.Supplier<Item> ANCIENT_WISDOM =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "ancient_wisdom"),
            () -> new AncientWisdom(properties("ancient_wisdom")
            .stacksTo(1).rarity(Rarity.RARE))
    );

    public static final java.util.function.Supplier<Item> HUNTER_BELT =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "hunter_belt"),
            () -> new HunterBelt(properties("hunter_belt")
                .stacksTo(1)
            )
    );
    public static final java.util.function.Supplier<Item> REINFORCED_HUNTER_BELT =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "reinforced_hunter_belt"),
            () -> new ReinforcedHunterBelt(properties("reinforced_hunter_belt")
                .stacksTo(1).rarity(Rarity.UNCOMMON)
            )
    );

    public static final java.util.function.Supplier<Item> CRIMSON_COVENANT_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "crimson_covenant_ring"),
            () -> new CrimsonCovenantRing(properties("crimson_covenant_ring")
                .stacksTo(1).rarity(Rarity.EPIC)
            )
    );

    public static final java.util.function.Supplier<SpellbookItem> FIRE_SPELLBOOK = register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "fire_spellbook"),
            () -> new SpellbookItem(properties("fire_spellbook")
                .stacksTo(1).rarity(Rarity.RARE)
                , com.yori3o.yo_relics.common.spell.SpellId.FIRE
            )
    );
    public static final java.util.function.Supplier<SpellbookItem> FROSTY_SPELLBOOK = register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "frosty_spellbook"),
            () -> new SpellbookItem(properties("frosty_spellbook")
                .stacksTo(1).rarity(Rarity.RARE)
                , com.yori3o.yo_relics.common.spell.SpellId.FROSTY
            )
    );
    public static final java.util.function.Supplier<SpellbookItem> NATURE_SPELLBOOK = register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "nature_spellbook"),
            () -> new SpellbookItem(properties("nature_spellbook")
                .stacksTo(1).rarity(Rarity.RARE)
                , com.yori3o.yo_relics.common.spell.SpellId.NATURE
            )
    );

    public static final java.util.function.Supplier<Item> MAGE_HAT = registerMageHat();

    private static Item.Properties properties(String name) {
        Item.Properties properties = new Item.Properties();
        //? if >=26.1 {
        properties.setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, name)));
        //? }
        return properties;
    }

    private static <T extends Item> java.util.function.Supplier<T> register(Identifier id, java.util.function.Supplier<T> factory) {
        return com.yori3o.yo_relics.impl.PlatformRegistries.item(id, factory);
    }

    public static void register() {
        
    }

    private static java.util.function.Supplier<Item> registerMageHat() {
        return register(Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "mage_hat"), ItemRegistry::createMageHat);
    }

    private static Item createMageHat() {
        //? if >=26.1 {
        Identifier id = Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "mage_hat");

        Item.Properties properties = new Item.Properties()
            .setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "mage_hat")))
            .humanoidArmor(ArmorTier.MAGE, ArmorType.HELMET)
            .attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, 
                    new AttributeModifier(Identifier.fromNamespaceAndPath("yo_relics", "armor_mage_hat"), 2, Operation.ADD_VALUE), 
                    EquipmentSlotGroup.HEAD
                )
                .add(AttributeRegistry.SPELL_DAMAGE, 
                    new AttributeModifier(Identifier.fromNamespaceAndPath("yo_relics", "spell_damage_mage_hat"), 0.15, Operation.ADD_MULTIPLIED_TOTAL), 
                    EquipmentSlotGroup.HEAD
                )
                .add(AttributeRegistry.SPELL_COOLDOWN, 
                    new AttributeModifier(Identifier.fromNamespaceAndPath("yo_relics", "spell_cooldown_mage_hat"), -0.1, Operation.ADD_MULTIPLIED_TOTAL), 
                    EquipmentSlotGroup.HEAD
                )
                .build()
            );

        Item registered;

        if (PlatformUtil.isModLoaded("geckolib")) {
            registered = com.yori3o.yo_relics.common.item.armor.MageHatCompat.create(properties);
        } else {
            registered = new Item(properties);
        }

        return registered;
        //? } else {
        /*return com.yori3o.yo_relics.impl.LegacyMageHat.create();
        *///? }
    }
}
