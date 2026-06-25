package com.yori3o.yo_relics.common.init;


import com.yori3o.yo_relics.common.YoRelics;
import com.yori3o.yo_relics.common.item.*;
import com.yori3o.yo_relics.common.item.armor.ArmorTier;
import com.yori3o.yo_relics.common.item.armor.MageHatGeckolib;
import com.yori3o.yo_relics.common.item.type.SpellbookItem;
import com.yori3o.yo_relics.impl.PlatformUtil;

import net.minecraft.core.Registry;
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
import net.minecraft.world.item.equipment.ArmorType;



public class ItemRegistry {

    
    public static final Item NETHERITE_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "netherite_ring"),
            new NetheriteRing(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "netherite_ring")))
            .stacksTo(1))
    );
    public static final Item EMERALD_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "emerald_ring"),
            new EmeraldRing(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "emerald_ring")))
            .stacksTo(1))
    );
    public static final Item DIAMOND_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "diamond_ring"),
            new DiamondRing(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "diamond_ring")))
            .stacksTo(1))
    );
    public static final Item AMETHYST_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "amethyst_ring"),
            new AmethystRing(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "amethyst_ring")))
            .stacksTo(1))
    );
    public static final Item QUARTZ_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "quartz_ring"),
            new QuartzRing(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "quartz_ring")))
            .stacksTo(1))
    );

    public static final Item GOLDEN_AGLET =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "golden_aglet"),
            new GoldenAglet(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "golden_aglet")))
            .stacksTo(1))
    );
    public static final Item AMETHYST_AGLET =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "amethyst_aglet"),
            new AmethystAglet(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "amethyst_aglet")))
            .stacksTo(1))
    );


    public static final Item FROSTY_SHIELD =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "frosty_shield"),
            new FrostyShield(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "frosty_shield")))
                .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final Item NETHERITE_SHIELD =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "netherite_shield"),
            new NetheriteShield(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "netherite_shield")))
            .stacksTo(1).rarity(Rarity.RARE).fireResistant())
    );
    public static final Item DISTORTED_SHIELD =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "distorted_shield"),
            new DistortedShield(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "distorted_shield")))
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final Item SUN_AMULET =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "sun_amulet"),
            new SunAmulet(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "sun_amulet")))
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final Item WITCH_VIAL =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "witch_vial"),
            new WitchVial(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "witch_vial")))
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final Item VOID_AMULET =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "void_amulet"),
            new VoidAmulet(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "void_amulet")))
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final Item FALLEN_ARCHER_QUIVER =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "fallen_archer_quiver"),
            new FallenArcherQuiver(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "fallen_archer_quiver")))
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final Item WATER_WALKING_BOOTS =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "water_walking_boots"),
            new WaterWalkingBoots(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "water_walking_boots")))
            .stacksTo(1).rarity(Rarity.RARE))
    );
    public static final Item CELESTIAL_AEGIS =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "celestial_aegis"),
            new CelestialAegis(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "celestial_aegis")))
            .stacksTo(1).rarity(Rarity.EPIC).fireResistant())
    );
    public static final Item ANCIENT_WISDOM =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "ancient_wisdom"),
            new AncientWisdom(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "ancient_wisdom")))
            .stacksTo(1).rarity(Rarity.RARE))
    );


    public static final Item HUNTER_BELT =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "hunter_belt"),
            new HunterBelt(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "hunter_belt")))
                .stacksTo(1)
            )
    );
    public static final Item REINFORCED_HUNTER_BELT =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "reinforced_hunter_belt"),
            new ReinforcedHunterBelt(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "reinforced_hunter_belt")))
                .stacksTo(1).rarity(Rarity.UNCOMMON)
            )
    );

    public static final Item CRIMSON_COVENANT_RING =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "crimson_covenant_ring"),
            new CrimsonCovenantRing(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "crimson_covenant_ring")))
                .stacksTo(1).rarity(Rarity.EPIC)
            )
    );

    public static final SpellbookItem FIRE_SPELLBOOK = (SpellbookItem)register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "fire_spellbook"),
            new FireSpellbook(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "fire_spellbook")))
                .stacksTo(1).rarity(Rarity.RARE)
            )
    );
    public static final SpellbookItem FROSTY_SPELLBOOK = (SpellbookItem)register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "frosty_spellbook"),
            new FrostySpellbook(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "frosty_spellbook")))
                .stacksTo(1).rarity(Rarity.RARE)
            )
    );
    public static final SpellbookItem NATURE_SPELLBOOK = (SpellbookItem)register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "nature_spellbook"),
            new NatureSpellbook(new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("yo_relics", "nature_spellbook")))
                .stacksTo(1).rarity(Rarity.RARE)
            )
    );

    public static final Item MAGE_HAT = registerMageHat();
    

    private static Item register(Identifier id, Item item) {
        Item registered = Registry.register(BuiltInRegistries.ITEM, id, item);

        return registered;
    }
    

    public static void register() {
        
    }

    private static Item registerMageHat() {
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
            registered = Registry.register(BuiltInRegistries.ITEM, id, new MageHatGeckolib(properties));
        } else {
            registered = Registry.register(BuiltInRegistries.ITEM, id, new Item(properties));
        }
        

        return registered;
    }
}
