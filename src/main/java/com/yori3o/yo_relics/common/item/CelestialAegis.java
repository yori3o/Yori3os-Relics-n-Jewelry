package com.yori3o.yo_relics.common.item;

import com.yori3o.yo_relics.common.YoRelicsClient;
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

public class CelestialAegis extends RelicItem {

  public static final float DASH_STRENGTH = 0.9f;

  public CelestialAegis(Item.Properties settings) {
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
        Attributes.KNOCKBACK_RESISTANCE,
        new AttributeModifier(
            id.withSuffix("yo_relics/knockback_resistance_celestial_aegis"),
            com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level())
                .celestialAegisKnockbackResistanceBonus,
            Operation.ADD_VALUE));
    consumer.accept(
        Attributes.ARMOR,
        new AttributeModifier(
            id.withSuffix("yo_relics/armor_celestial_aegis"),
            com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level())
                .celestialAegisArmorBonus,
            Operation.ADD_VALUE));
    consumer.accept(
        Attributes.MAX_HEALTH,
        new AttributeModifier(
            id.withSuffix("yo_relics/max_health_celestial_aegis"),
            com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level())
                .celestialAegisHealthBonus,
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
                "item.yo_relics.celestial_aegis.desc",
                YoRelicsClient.DASH.getTranslatedKeyMessage(),
                com.yori3o.yo_relics.common.config.GameRules.client().dashCelestialAegisCooldown)
            .withColor(0xAAAAAA));
    consumer.accept(
        Component.translatable("item.yo_relics.celestial_aegis.desc_2").withColor(0xAAAAAA));
    consumer.accept(
        Component.translatable("item.yo_relics.celestial_aegis.desc_3").withColor(0xAAAAAA));
  }

  @Override
  public void tick(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    super.tick(stack, slot, entity);
    if (!entity.level().isClientSide() && entity.getTicksFrozen() > 0) entity.setTicksFrozen(0);
  }

  @Override
  public Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return SoundEvents.ARMOR_EQUIP_NETHERITE;
  }
}
