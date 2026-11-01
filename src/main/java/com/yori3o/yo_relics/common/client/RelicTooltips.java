package com.yori3o.yo_relics.common.client;

import com.yori3o.yo_relics.common.accessory.*;
import com.yori3o.yo_relics.common.item.type.SpellbookItem;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;

/**
 * Item tooltips use the same bonus descriptions as the server, without the accessory API's cache.
 */
public final class RelicTooltips {
  private RelicTooltips() {}

  public static void append(RelicItem item, ItemStack stack, Consumer<Component> out) {
    var player = Minecraft.getInstance().player;
    if (player == null || item instanceof SpellbookItem) return;
    BiConsumer<Holder<Attribute>, AttributeModifier> appendModifier =
        (attribute, modifier) -> {
          double amount = modifier.amount();
          if (!Double.isFinite(amount) || amount == 0) return;
          double displayed =
              modifier.operation() == AttributeModifier.Operation.ADD_VALUE
                  ? attribute.equals(Attributes.KNOCKBACK_RESISTANCE) ? amount * 10 : amount
                  : amount * 100;
          String number =
              java.math.BigDecimal.valueOf(Math.round(Math.abs(displayed) * 100) / 100.0)
                  .stripTrailingZeros()
                  .toPlainString();
          out.accept(
              Component.translatable(
                      "attribute.modifier."
                          + (amount > 0 ? "plus." : "take.")
                          + modifier.operation().id(),
                      number,
                      Component.translatable(attribute.value().getDescriptionId()))
                  .withStyle(attribute.value().getStyle(amount > 0)));
        };
    item.collectAttributeModifiers(
        stack,
        new AccessorySlot(null),
        player,
        Identifier.fromNamespaceAndPath("yo_relics", "tooltip/"),
        appendModifier);
    DynamicRelicModifiers.forEachModifier(player, item, appendModifier);
  }
}
