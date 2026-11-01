package com.yori3o.yo_relics.common.item;

import com.yori3o.yo_relics.common.accessory.AccessorySlot;
import com.yori3o.yo_relics.common.accessory.RelicItem;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class HunterBelt extends RelicItem {

  public HunterBelt(Item.Properties settings) {
    super(settings);
  }

  @Override
  public void collectAttributeModifiers(
      ItemStack stack,
      AccessorySlot slot,
      LivingEntity entity,
      Identifier id,
      BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
    consumer.accept(
        Attributes.ARMOR,
        new AttributeModifier(
            id.withSuffix("yo_relics/armor_hunter_belt"),
            com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level())
                .hunterBeltArmorBonus,
            Operation.ADD_VALUE));
  }

  @Override
  public void appendRelicTooltip(
      ItemStack stack,
      net.minecraft.world.item.Item.TooltipContext context,
      Consumer<Component> consumer,
      TooltipFlag tooltipFlag) {
    consumer.accept(
        Component.translatable(
                "item.yo_relics.hunter_belt.desc",
                String.valueOf(
                        com.yori3o.yo_relics.common.config.GameRules.client()
                            .hunterBeltLootingChanceBonus)
                    + "%")
            .withColor(0xAAAAAA));
  }

  @Override
  public Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return SoundEvents.ARMOR_EQUIP_LEATHER;
  }
}
