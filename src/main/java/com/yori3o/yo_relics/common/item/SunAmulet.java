package com.yori3o.yo_relics.common.item;

import com.yori3o.yo_relics.common.accessory.AccessorySlot;
import com.yori3o.yo_relics.common.accessory.RelicItem;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class SunAmulet extends RelicItem {

  public SunAmulet(Item.Properties settings) {
    super(settings);
  }

  @Override
  public void appendRelicTooltip(
      ItemStack stack,
      net.minecraft.world.item.Item.TooltipContext context,
      Consumer<Component> consumer,
      TooltipFlag tooltipFlag) {
    consumer.accept(Component.translatable("item.yo_relics.sun_amulet.desc").withColor(0xAAAAAA));
  }

  @Override
  public void tick(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    super.tick(stack, slot, entity);
    Level world = entity.level();

    if (!world.isClientSide()) {
      if (entity.tickCount % 100 == 0) {
        if (world.dimensionTypeRegistration().is(Identifier.withDefaultNamespace("overworld"))) {
          long dayTime = Math.floorMod(world.getOverworldClockTime(), 24000L);
          if (dayTime < 12000) {
            if (world.canSeeSky(entity.blockPosition())
                && !world.isRaining()
                && entity.getDeltaMovement().lengthSqr() < 0.01
                && entity.getHealth() < entity.getMaxHealth()) {

              entity.heal(1);
            }
          }
        }
      }
    }
  }

  @Override
  public Holder<SoundEvent> getEquipSound(
      ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    return SoundEvents.ARMOR_EQUIP_LEATHER;
  }
}
