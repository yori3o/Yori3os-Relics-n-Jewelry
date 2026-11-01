package com.yori3o.yo_relics.common.accessory;

import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;

/** Gameplay callbacks shared by Trinkets, Trinkets Updated and Curios. */
public interface AccessoryBehavior {
  default void tick(ItemStack stack, AccessorySlot slot, LivingEntity entity) {}

  default void onEquip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {}

  default void onUnequip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {}

  default boolean canEquip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return true;
  }

  default boolean canUnequip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return !net.minecraft.world.item.enchantment.EnchantmentHelper.has(
            stack,
            net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)
        || entity instanceof net.minecraft.world.entity.player.Player player && player.isCreative();
  }

  default boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
    return true;
  }

  default Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return SoundEvents.ARMOR_EQUIP_GENERIC;
  }

  default DropRule getDropRule(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return DropRule.DEFAULT;
  }

  default void forEachTrinketModifier(
      ItemStack stack,
      AccessorySlot slot,
      LivingEntity entity,
      Identifier id,
      BiConsumer<Holder<Attribute>, AttributeModifier> out) {}

  default void forEachSlotModifier(
      LivingEntity entity, Identifier id, BiConsumer<String, AttributeModifier> out) {}
}
