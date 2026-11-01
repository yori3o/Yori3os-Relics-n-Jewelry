package com.yori3o.yo_relics.common;

import com.yori3o.yo_relics.common.init.ItemRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class RelicLoot {
  private static final Identifier BASTION_TREASURE =
      Identifier.fromNamespaceAndPath("minecraft", "chests/bastion_treasure");
  private static final Identifier MINESHAFT =
      Identifier.fromNamespaceAndPath("minecraft", "chests/abandoned_mineshaft");
  private static final Identifier JUNGLE_TEMPLE =
      Identifier.fromNamespaceAndPath("minecraft", "chests/jungle_temple");
  private static final Identifier WITCH =
      Identifier.fromNamespaceAndPath("minecraft", "entities/witch");
  private static final Identifier END_CITY_TREASURE =
      Identifier.fromNamespaceAndPath("minecraft", "chests/end_city_treasure");
  private static final Identifier ANCIENT_CITY_ICE_BOX =
      Identifier.fromNamespaceAndPath("minecraft", "chests/ancient_city_ice_box");
  private static final Identifier ANCIENT_CITY =
      Identifier.fromNamespaceAndPath("minecraft", "chests/ancient_city");
  private static final Identifier IGLOO =
      Identifier.fromNamespaceAndPath("minecraft", "chests/igloo_chest");
  private static final Identifier SIMPLE_DUNGEON =
      Identifier.fromNamespaceAndPath("minecraft", "chests/simple_dungeon");
  private static final Identifier STRONGHOLD_CORRIDOR =
      Identifier.fromNamespaceAndPath("minecraft", "chests/stronghold_corridor");
  private static final Identifier NETHER_BRIDGE =
      Identifier.fromNamespaceAndPath("minecraft", "chests/nether_bridge");
  private static final Identifier UNDERWATER_RUIN_BIG =
      Identifier.fromNamespaceAndPath("minecraft", "chests/underwater_ruin_big");
  private static final Identifier UNDERWATER_RUIN_SMALL =
      Identifier.fromNamespaceAndPath("minecraft", "chests/underwater_ruin_small");
  private static final Identifier SHIPWRECK_TREASURE =
      Identifier.fromNamespaceAndPath("minecraft", "chests/shipwreck_treasure");
  private static final Identifier DESERT_PYRAMID =
      Identifier.fromNamespaceAndPath("minecraft", "chests/desert_pyramid");

  // mod support
  private static final Identifier IGLOO_TERRALITH =
      Identifier.fromNamespaceAndPath("terralith", "igloo");
  private static final Identifier UNDERGROUND_TERRALITH =
      Identifier.fromNamespaceAndPath("terralith", "underground/chest");

  private static final Identifier ANCIENT_CITY_DNT =
      Identifier.fromNamespaceAndPath("nova_structures", "chests/ancient_city");
  private static final Identifier END_CASTLE_DNT =
      Identifier.fromNamespaceAndPath("nova_structures", "chests/end_castle/greater_loot");
  private static final Identifier UNDEAD_CRYPT_DNT =
      Identifier.fromNamespaceAndPath("nova_structures", "chests/undead_crypts_grave");
  private static final Identifier CREEPING_CRYPT_DNT =
      Identifier.fromNamespaceAndPath("nova_structures", "chests/creeping_crypt/crypt_grave");
  private static final Identifier NETHER_PORT_DNT =
      Identifier.fromNamespaceAndPath("nova_structures", "chests/nether_port/nether_port_chest");

  private static final Identifier END_CITY_ENDERSCAPE =
      Identifier.fromNamespaceAndPath("enderscape", "end_city/chest");
  private static final Identifier STRONGHOLD_GARDEN_ENDERSCAPE =
      Identifier.fromNamespaceAndPath("enderscape", "stronghold/chest/garden");
  private static final Identifier STRONGHOLD_ARMORY_ENDERSCAPE =
      Identifier.fromNamespaceAndPath("enderscape", "stronghold/chest/armory");
  private static final Identifier STRONGHOLD_ALTAR_ENDERSCAPE =
      Identifier.fromNamespaceAndPath("enderscape", "stronghold/chest/altar");

  private static final Identifier ICEOLOGER_CABIN_FNF =
      Identifier.fromNamespaceAndPath("friendsandfoes", "chests/iceologer_cabin");

  private static final Identifier ILLUSIONER_TOWER_II =
      Identifier.fromNamespaceAndPath("illagerinvasion", "chests/illusioner_tower_stairs");

  private static final Identifier SANCTUM_POWER_INC =
      Identifier.fromNamespaceAndPath("incendium", "sanctum/power_loot");
  private static final Identifier SANCTUM_COMMON_INC =
      Identifier.fromNamespaceAndPath("incendium", "sanctum/common_loot");
  private static final Identifier CASTLE_MONUMENT_BARREL_INC =
      Identifier.fromNamespaceAndPath("incendium", "castle/barrel/monument");
  private static final Identifier CASTLE_ICE_BARREL_INC =
      Identifier.fromNamespaceAndPath("incendium", "castle/barrel/ice");
  private static final Identifier CASTLE_FOOD_BARREL_INC =
      Identifier.fromNamespaceAndPath("incendium", "castle/barrel/food");

  private static final Identifier YO_TRASH_BOSS =
      Identifier.fromNamespaceAndPath("yo_trash", "entities/boss");

  public static void append(Identifier key, java.util.function.Consumer<LootPool> pools) {
    if (key.equals(BASTION_TREASURE)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.NETHERITE_SHIELD.get()).setWeight(3))
              .add(EmptyLootItem.emptyItem().setWeight(4))
              .build();

      pools.accept(pool);
    } else if (key.equals(WITCH)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.WITCH_VIAL.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(3))
              .build();

      pools.accept(pool);
    } else if (key.equals(JUNGLE_TEMPLE) || key.equals(MINESHAFT)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.SUN_AMULET.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(9))
              .build();

      pools.accept(pool);
    } else if (key.equals(STRONGHOLD_GARDEN_ENDERSCAPE)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.SUN_AMULET.get()).setWeight(1))
              .add(LootItem.lootTableItem(ItemRegistry.NATURE_SPELLBOOK.get()).setWeight(1))
              .build();

      pools.accept(pool);
    } else if (key.equals(END_CITY_TREASURE)
        || key.equals(END_CITY_ENDERSCAPE)
        || key.equals(END_CASTLE_DNT)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.VOID_AMULET.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(14))
              .build();

      pools.accept(pool);
    } else if (key.equals(ANCIENT_CITY_ICE_BOX)
        || key.equals(IGLOO)
        || key.equals(IGLOO_TERRALITH)
        || key.equals(ICEOLOGER_CABIN_FNF)
        || key.equals(CASTLE_ICE_BARREL_INC)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.FROSTY_SHIELD.get()).setWeight(2))
              .add(LootItem.lootTableItem(ItemRegistry.FROSTY_SPELLBOOK.get()).setWeight(2))
              .add(LootItem.lootTableItem(ItemRegistry.ANCIENT_WISDOM.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(5))
              .build();

      pools.accept(pool);
    } else if (key.equals(ANCIENT_CITY) || key.equals(ANCIENT_CITY_DNT)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.DISTORTED_SHIELD.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(29))
              .build();

      pools.accept(pool);
    } else if (key.equals(SIMPLE_DUNGEON)
        || key.equals(STRONGHOLD_ALTAR_ENDERSCAPE)
        || key.equals(STRONGHOLD_ARMORY_ENDERSCAPE)
        || key.equals(STRONGHOLD_CORRIDOR)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.FALLEN_ARCHER_QUIVER.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(17))
              .build();

      pools.accept(pool);
    } else if (key.equals(CREEPING_CRYPT_DNT)
        || key.equals(UNDEAD_CRYPT_DNT)
        || key.equals(UNDERGROUND_TERRALITH)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.FALLEN_ARCHER_QUIVER.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(27))
              .build();

      pools.accept(pool);

    } else if (key.equals(UNDERWATER_RUIN_BIG) || key.equals(UNDERWATER_RUIN_SMALL)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.WATER_WALKING_BOOTS.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(13))
              .build();

      pools.accept(pool);
    } else if (key.equals(SHIPWRECK_TREASURE) || key.equals(CASTLE_MONUMENT_BARREL_INC)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.WATER_WALKING_BOOTS.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(5))
              .build();

      pools.accept(pool);
    } else if (key.equals(NETHER_BRIDGE)
        || key.equals(CASTLE_FOOD_BARREL_INC)
        || key.equals(SANCTUM_COMMON_INC)
        || key.equals(NETHER_PORT_DNT)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.FIRE_SPELLBOOK.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(39))
              .build();

      pools.accept(pool);
    } else if (key.equals(ILLUSIONER_TOWER_II) || key.equals(SANCTUM_POWER_INC)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.FIRE_SPELLBOOK.get()).setWeight(2))
              .add(LootItem.lootTableItem(ItemRegistry.ANCIENT_WISDOM.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(6))
              .build();

      pools.accept(pool);
    } else if (key.equals(YO_TRASH_BOSS)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.FIRE_SPELLBOOK.get()).setWeight(1))
              .add(LootItem.lootTableItem(ItemRegistry.NATURE_SPELLBOOK.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(1))
              .build();

      pools.accept(pool);
    } else if (key.equals(DESERT_PYRAMID)) {

      LootPool pool =
          LootPool.lootPool()
              .setRolls(ConstantValue.exactly(1.0F))
              .add(LootItem.lootTableItem(ItemRegistry.ANCIENT_WISDOM.get()).setWeight(1))
              .add(EmptyLootItem.emptyItem().setWeight(5))
              .build();

      pools.accept(pool);
    }
  }
}
