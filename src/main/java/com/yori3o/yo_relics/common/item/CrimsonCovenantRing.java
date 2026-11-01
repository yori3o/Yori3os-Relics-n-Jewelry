package com.yori3o.yo_relics.common.item;

import com.yori3o.yo_relics.common.accessory.AccessorySlot;
import com.yori3o.yo_relics.common.accessory.DropRule;
import com.yori3o.yo_relics.common.accessory.RelicItem;
import com.yori3o.yo_relics.common.network.ServerSender;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class CrimsonCovenantRing extends RelicItem {

  public CrimsonCovenantRing(Item.Properties settings) {
    super(settings);
  }

  @Override
  public void onEquip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
      ServerSender.sendHardModeToPlayer(player, true);
    }
  }

  @Override
  public void onUnequip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
      ServerSender.sendHardModeToPlayer(player, false);
    }
    super.onUnequip(stack, slot, entity);
  }

  @Override
  public boolean canUnequip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return entity instanceof Player player && player.isCreative();
  }

  @Override
  public void forEachSlotModifier(
      LivingEntity entity, Identifier id, BiConsumer<String, AttributeModifier> consumer) {
    consumer.accept(
        "other/amulet",
        new AttributeModifier(
            id.withSuffix("yo_relics/amulet_slot_crimson_covenant_ring"),
            1,
            AttributeModifier.Operation.ADD_VALUE));
  }

  @Override
  public void appendRelicTooltip(
      ItemStack stack,
      net.minecraft.world.item.Item.TooltipContext context,
      Consumer<Component> consumer,
      TooltipFlag tooltipFlag) {
    if (!Minecraft.getInstance().hasShiftDown()) {
      consumer.accept(
          Component.translatable("item.yo_relics.crimson_covenant_ring.desc_lore")
              .withColor(0xFFAA00));
      consumer.accept(
          Component.translatable("item.yo_relics.crimson_covenant_ring.desc_lore_2")
              .withColor(0xFFAA00));
      consumer.accept(
          Component.translatable("item.yo_relics.crimson_covenant_ring.desc_press_shift")
              .withColor(0xAAAAAA));
    } else {
      consumer.accept(
          Component.translatable("item.yo_relics.crimson_covenant_ring.desc_1")
              .withColor(0xAAAAAA));
      consumer.accept(
          Component.translatable("item.yo_relics.crimson_covenant_ring.desc_2")
              .withColor(0xAAAAAA));
      consumer.accept(
          Component.translatable(
                  "item.yo_relics.crimson_covenant_ring.desc_3",
                  String.valueOf(
                          Math.round(
                              (com.yori3o.yo_relics.common.config.GameRules.client()
                                          .crimsonCovenantRingDamageMultiplier
                                      - 1)
                                  * 100))
                      + "%")
              .withColor(0xAAAAAA));
      consumer.accept(
          Component.translatable(
                  "item.yo_relics.crimson_covenant_ring.desc_4",
                  String.valueOf(
                      -com.yori3o.yo_relics.common.config.GameRules.client()
                          .crimsonCovenantRingHealthReduction))
              .withColor(0xAAAAAA));
      consumer.accept(
          Component.translatable("item.yo_relics.crimson_covenant_ring.desc_5")
              .withColor(0xAA0000));
    }
  }

  @Override
  public Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return SoundEvents.ARMOR_EQUIP_NETHERITE;
  }

  @Override
  public DropRule getDropRule(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return DropRule.KEEP;
  }

  @Override
  public void tick(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    super.tick(stack, slot, entity);
  }
}
