package com.yori3o.yo_relics.common.item;

import com.yori3o.yo_relics.common.accessory.AccessorySlot;
import com.yori3o.yo_relics.common.accessory.RelicItem;
import com.yori3o.yo_relics.common.network.ServerSender;
import com.yori3o.yo_relics.common.util.PlayerCustomData;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class VoidAmulet extends RelicItem {

  public static final Identifier HEALTH_MODIFIER_ID =
      Identifier.fromNamespaceAndPath("yo_relics", "max_health_void_amulet_decrease");

  public VoidAmulet(Item.Properties settings) {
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
                "item.yo_relics.void_amulet.desc",
                (com.yori3o.yo_relics.common.config.GameRules.client().voidAmuletCooldown / 60))
            .withColor(0xAAAAAA));
    consumer.accept(
        Component.translatable(
                "item.yo_relics.void_amulet.desc_2",
                -com.yori3o.yo_relics.common.config.GameRules.client().voidAmuletHealthReduction)
            .withColor(0xAAAAAA));
  }

  @Override
  public void tick(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
    super.tick(stack, slot, entity);
    Level world = entity.level();

    if (!world.isClientSide() && entity instanceof net.minecraft.server.level.ServerPlayer) {
      if (world.dimension().equals(Level.END)) {
        if (entity.getY() < 0) {
          long lastUse = ((PlayerCustomData) entity).getVoidAmuletLastUse();
          if (world.getGameTime() - lastUse
              >= com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level())
                      .voidAmuletCooldown
                  * 20) {

            AttributeInstance ai = entity.getAttribute(Attributes.MAX_HEALTH);

            // Equipment bonuses must not fund a permanent health penalty.
            AttributeInstance permanentHealth = new AttributeInstance(ai.getAttribute(), ignored -> {});
            //? if >=26.1 {
            permanentHealth.setBaseValue(ai.getBaseValue());
            ai.getPermanentModifiers().forEach(permanentHealth::addPermanentModifier);
            //? } else {
            /*permanentHealth.load(ai.save());
            *///? }
            double availableHealth = Math.min(ai.getValue(), permanentHealth.getValue());
            if (availableHealth <= 2) return;

            if (!ai.hasModifier(HEALTH_MODIFIER_ID)) {
              ai.addPermanentModifier(
                  new AttributeModifier(
                      HEALTH_MODIFIER_ID,
                      com.yori3o.yo_relics.common.util.AbilityRules.healthChange(
                          availableHealth,
                          com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level())
                              .voidAmuletHealthReduction,
                          2),
                      Operation.ADD_VALUE));
            } else {
              AttributeModifier attribute = ai.getModifier(HEALTH_MODIFIER_ID);
              double value =
                  attribute.amount()
                      + com.yori3o.yo_relics.common.util.AbilityRules.healthChange(
                          availableHealth,
                          com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level())
                              .voidAmuletHealthReduction,
                          2);
              ai.addOrReplacePermanentModifier(
                  new AttributeModifier(HEALTH_MODIFIER_ID, value, Operation.ADD_VALUE));
            }

            entity.setHealth(Math.min(entity.getHealth(), entity.getMaxHealth()));

            ((PlayerCustomData) entity).setVoidAmuletLastUse(world.getGameTime());

            ServerSender.voidAmuletUse(((Player) entity), world.getGameTime());

            entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 400, 3, true, true));
            entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 520, 0, true, true));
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
