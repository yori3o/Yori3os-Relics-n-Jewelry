//? if >=26.1 {
package com.yori3o.yo_relics.common.item.armor;

import java.util.Map;

import com.google.common.collect.Maps;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class ArmorTier {

    private static final Map<ArmorType, Integer> MAGE_ARMOR_DEFENSE = Maps.newEnumMap(Map.of(
        ArmorType.BOOTS, 2, 
        ArmorType.LEGGINGS, 5, 
        ArmorType.CHESTPLATE, 6, 
        ArmorType.HELMET, 2, 
        ArmorType.BODY, 6
    ));
    public static final ResourceKey<EquipmentAsset> MAGE_ARMOR_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("yo_relics", "mage_hat"));

  public static void register() {}
  
  public static final ArmorMaterial MAGE = new ArmorMaterial(
        90,
        MAGE_ARMOR_DEFENSE,
        7,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        0,
        0,
        net.minecraft.tags.ItemTags.REPAIRS_LEATHER_ARMOR,
        MAGE_ARMOR_ASSET
  );
}
//? }
