package com.yori3o.yo_relics.common.item.type;

import com.yori3o.yo_relics.common.accessory.AccessorySlot;
import com.yori3o.yo_relics.common.accessory.RelicItem;
import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.init.ComponentRegistry;
import com.yori3o.yo_relics.common.spell.SpellId;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;

/** The default component defines a book's spells; each stack can override that composition. */
public class SpellbookItem extends RelicItem {
  public SpellbookItem(Properties properties, SpellId... spells) {
    super(withSpells(properties, spells));
  }

  private static Properties withSpells(Properties properties, SpellId[] spells) {
    var defaults = java.util.Arrays.stream(spells).distinct().toList();
    if (defaults.isEmpty())
      throw new IllegalArgumentException("A spellbook must grant at least one spell");
    return properties.component(ComponentRegistry.SPELLS.get(), defaults);
  }

  public final List<SpellId> spells(ItemStack stack) {
    return stack.getOrDefault(ComponentRegistry.SPELLS.get(), List.of());
  }

  @Override
  public void appendRelicTooltip(
      ItemStack stack, TooltipContext context, Consumer<Component> out, TooltipFlag flag) {
    var rules = GameRules.client();
    for (var spell : spells(stack)) {
      out.accept(Component.translatable(spell.translationKey()).withColor(0xFFCC66));
      out.accept(
          Component.translatable(
                  "tooltip.yo_relics.spell_parameters",
                  spell.baseDamage(rules),
                  spell.baseCooldown(rules),
                  spell.xpCost(rules))
              .withColor(0xAAAAAA));
    }
    out.accept(
        Component.translatable(
                "tooltip.yo_relics.spell_selection",
                com.yori3o.yo_relics.common.YoRelicsClient.SPELL.getTranslatedKeyMessage())
            .withColor(0xAAAAAA));
  }

  @Override
  public Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return SoundEvents.ARMOR_EQUIP_LEATHER;
  }
}
