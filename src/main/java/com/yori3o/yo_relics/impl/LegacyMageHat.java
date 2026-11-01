//? if <26.1 {
/*package com.yori3o.yo_relics.impl;
import com.yori3o.yo_relics.common.init.AttributeRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
public final class LegacyMageHat {
 public static final net.minecraft.core.Holder<ArmorMaterial> MATERIAL = net.minecraft.core.Holder.direct(new ArmorMaterial(
  java.util.Map.of(ArmorItem.Type.HELMET, 2), 7, net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER,
  () -> net.minecraft.world.item.crafting.Ingredient.of(Items.LEATHER),
  java.util.List.of(new ArmorMaterial.Layer(Identifier.fromNamespaceAndPath("yo_relics", "mage_hat"))), 0, 0));
 public static Item create() {
  var properties = new Item.Properties().durability(990).stacksTo(1).attributes(ItemAttributeModifiers.builder()
   .add(Attributes.ARMOR, new AttributeModifier(Identifier.fromNamespaceAndPath("yo_relics", "armor_mage_hat"), 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
   .add(AttributeRegistry.SPELL_DAMAGE, new AttributeModifier(Identifier.fromNamespaceAndPath("yo_relics", "spell_damage_mage_hat"), .15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.HEAD)
   .add(AttributeRegistry.SPELL_COOLDOWN, new AttributeModifier(Identifier.fromNamespaceAndPath("yo_relics", "spell_cooldown_mage_hat"), -.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.HEAD).build());
  if (PlatformUtil.isModLoaded("geckolib")) return com.yori3o.yo_relics.common.item.armor.LegacyMageHatCompat.create(properties);
  return new ArmorItem(MATERIAL, ArmorItem.Type.HELMET, properties);
 }
}
*///? }
