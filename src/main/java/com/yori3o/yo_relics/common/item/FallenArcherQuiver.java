package com.yori3o.yo_relics.common.item;

import com.yori3o.yo_relics.common.accessory.AccessorySlot;
import com.yori3o.yo_relics.common.accessory.RelicItem;
import com.yori3o.yo_relics.impl.PlatformUtil;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class FallenArcherQuiver extends RelicItem {

  public FallenArcherQuiver(Item.Properties settings) {
    super(settings);
  }

  @Override
  public void appendRelicTooltip(
      ItemStack stack,
      net.minecraft.world.item.Item.TooltipContext context,
      Consumer<Component> consumer,
      TooltipFlag tooltipFlag) {
    consumer.accept(
        Component.translatable(
                "item.yo_relics.fallen_archer_quiver.desc",
                String.valueOf(
                        Math.round(
                            com.yori3o.yo_relics.common.config.GameRules.client()
                                    .fallenArcherQuiverSaveArrowChance
                                * 100))
                    + "%")
            .withColor(0xAAAAAA));
    if (!PlatformUtil.isModLoaded("puffish_attributes")) {
      consumer.accept(
          Component.translatable("item.yo_relics.fallen_archer_quiver.desc_pa_suggest")
              .withColor(0xAAAAAA));
    }
  }

  @Override
  public Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return SoundEvents.ARMOR_EQUIP_LEATHER;
  }
}
