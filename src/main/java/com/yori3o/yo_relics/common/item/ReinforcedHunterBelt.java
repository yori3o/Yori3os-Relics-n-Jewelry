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

public class ReinforcedHunterBelt extends RelicItem {

  public ReinforcedHunterBelt(Item.Properties settings) {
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
            id.withSuffix("yo_relics/armor_reinforced_hunter_belt"),
            com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level())
                .reinforcedHunterBeltArmorBonus,
            Operation.ADD_VALUE));
  }

  @Override
  public void forEachSlotModifier(
      LivingEntity entity, Identifier id, BiConsumer<String, AttributeModifier> consumer) {
    // Curios also asks for modifiers without a wearer when building item tooltips.
    var rules = entity == null
        ? com.yori3o.yo_relics.common.config.GameRules.client()
        : com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level());
    consumer.accept(
        "other/amulet",
        new AttributeModifier(
            id.withSuffix("yo_relics/amulet_slot_reinforced_hunter_belt"),
            rules.reinforcedHunterBeltAmuletSlotBonus,
            AttributeModifier.Operation.ADD_VALUE));
  }

  @Override
  public void appendRelicTooltip(
      ItemStack stack,
      net.minecraft.world.item.Item.TooltipContext context,
      Consumer<Component> consumer,
      TooltipFlag tooltipFlag) {
    consumer.accept(
        Component.translatable(
                "item.yo_relics.reinforced_hunter_belt.desc",
                String.valueOf(
                        com.yori3o.yo_relics.common.config.GameRules.client()
                            .reinforcedHunterBeltLootingChanceBonus)
                    + "%")
            .withColor(0xAAAAAA));
  }

  @Override
  public Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return SoundEvents.ARMOR_EQUIP_CHAIN;
  }
}
