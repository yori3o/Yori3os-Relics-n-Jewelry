package com.yori3o.yo_relics.common.accessory;

import com.yori3o.yo_relics.common.config.GameRules;
import java.util.function.*;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;

/**
 * Shared implementation of simple rings, aglets and shields; special behavior stays in dedicated
 * items.
 */
public final class ConfiguredRelicItem extends RelicItem {
  private final RelicDefinition definition;

  public ConfiguredRelicItem(Properties properties, RelicDefinition definition) {
    super(properties);
    this.definition = definition;
  }

  @Override
  public void collectAttributeModifiers(
      ItemStack stack,
      AccessorySlot slot,
      LivingEntity entity,
      Identifier id,
      BiConsumer<Holder<Attribute>, AttributeModifier> out) {
    var rules = GameRules.forLevel(entity.level());
    for (var bonus : definition.bonuses())
      out.accept(
          bonus.attribute(),
          new AttributeModifier(
              id.withSuffix(bonus.idSuffix()),
              bonus.value().applyAsDouble(rules),
              bonus.operation()));
  }

  @Override
  public Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return definition.sound();
  }

  @Override
  public void appendRelicTooltip(
      ItemStack stack, TooltipContext context, Consumer<Component> out, TooltipFlag flag) {
    if (definition.tooltipKey() != null)
      out.accept(Component.translatable(definition.tooltipKey()).withColor(0xAAAAAA));
  }
}
