package com.yori3o.yo_relics.common.event;

import com.yori3o.yo_relics.common.accessory.Equipment;
import com.yori3o.yo_relics.common.accessory.EquipmentView;
import com.yori3o.yo_relics.common.init.EffectRegistry;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.network.ServerSender;
import com.yori3o.yo_relics.common.util.PlayerCustomData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ServerEvents {

  private static final Identifier HEALTH_MODIFIER_ID =
      Identifier.fromNamespaceAndPath("yo_relics", "max_health_after_die_decrease");

  public static boolean netheriteShieldCheck(LivingEntity entity, DamageSource source) {
    if (!(entity instanceof Player player)) return true;

    if (source.is(DamageTypes.ON_FIRE)) {
      EquipmentView tc = Equipment.of(player);
      if (tc.isEquipped(ItemRegistry.NETHERITE_SHIELD.get())
          || tc.isEquipped(ItemRegistry.CELESTIAL_AEGIS.get())) {
        entity.clearFire();
        return false;
      }
    } else if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.HOT_FLOOR)) {
      EquipmentView tc = Equipment.of(player);
      if (tc.isEquipped(ItemRegistry.NETHERITE_SHIELD.get())
          || tc.isEquipped(ItemRegistry.CELESTIAL_AEGIS.get())) {
        return false;
      }
    }
    return true;
  }

  public static boolean frostyShieldCheck(LivingEntity entity, DamageSource source) {
    if (!(entity instanceof Player player)) return true;

    if (source.is(DamageTypes.FREEZE)) {
      EquipmentView tc = Equipment.of(player);
      if (tc.isEquipped(ItemRegistry.FROSTY_SHIELD.get())
          || tc.isEquipped(ItemRegistry.CELESTIAL_AEGIS.get())) {
        return false;
      }
    }
    return true;
  }

  public static void witchVialCheckAttack(LivingEntity entity, DamageSource source) {
    if (source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof LivingEntity) {
      if (Equipment.of((LivingEntity) source.getEntity())
          .isEquipped(ItemRegistry.WITCH_VIAL.get())) {
        entity.addEffect(new MobEffectInstance(MobEffects.POISON, 121, 0, false, true));
      }
    }
  }

  public static void frostyShieldCheckAttack(LivingEntity entity, DamageSource source) {
    if (source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof LivingEntity) {
      EquipmentView tc = Equipment.of((LivingEntity) source.getEntity());
      if (tc.isEquipped(ItemRegistry.FROSTY_SHIELD.get())
          || tc.isEquipped(ItemRegistry.CELESTIAL_AEGIS.get())) {
        entity.addEffect(new MobEffectInstance(EffectRegistry.FREEZE, 200, 0, false, true));
      }
    }
  }

  public static void giveCrimsonCovenantRing(Player player) {
    if (!((PlayerCustomData) player).isCrimsonCovenantRingWasReceived()) {
      var ring = new ItemStack(ItemRegistry.CRIMSON_COVENANT_RING.get());
      if (!player.addItem(ring)) {
        var dropped =
            new net.minecraft.world.entity.item.ItemEntity(
                player.level(), player.getX(), player.getY(), player.getZ(), ring);
        dropped.setDefaultPickUpDelay();
        player.level().addFreshEntity(dropped);
      }
      ((PlayerCustomData) player).setCrimsonCovenantRingWasReceived(true);
    }
  }

  public static void checkVoidAmuletCooldown(Player player) {
    long lastUse = ((PlayerCustomData) player).getVoidAmuletLastUse();
    if (player.level().getGameTime() - lastUse
        < com.yori3o.yo_relics.common.config.GameRules.server().voidAmuletCooldown * 20) {
      ServerSender.voidAmuletUse(player, lastUse);
    }
  }

  public static void checkCrimsonCovenantRingIsEquipped(Player player) {
    ServerSender.sendHardModeToPlayer(
        player, Equipment.of(player).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING.get()));
  }

  public static void decreasePlayerHealthAfterDeath(ServerPlayer oldPlayer, ServerPlayer player) {
    AttributeInstance oldHealth = oldPlayer.getAttribute(Attributes.MAX_HEALTH);
    AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
    if (oldHealth == null || health == null) return;
    AttributeModifier oldPenalty = oldHealth.getModifier(HEALTH_MODIFIER_ID);
    double amount = oldPenalty == null ? 0 : oldPenalty.amount();
    if (Equipment.of(oldPlayer).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING.get())
        || Equipment.of(player).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING.get())) {
      double reduction =
          com.yori3o.yo_relics.common.config.GameRules.server().crimsonCovenantRingHealthReduction;
      // Equipment may have been dropped. Its old health bonus must not fund a permanent penalty.
      double survivingHealth = Math.min(oldHealth.getValue(), health.getValue());
      amount +=
          com.yori3o.yo_relics.common.util.AbilityRules.healthChange(survivingHealth, reduction, 6);
    }
    if (amount != 0)
      health.addOrReplacePermanentModifier(
          new AttributeModifier(HEALTH_MODIFIER_ID, amount, Operation.ADD_VALUE));
    player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
  }

  public static void copyAdditionalData(ServerPlayer oldPlayer, ServerPlayer player) {
    PlayerCustomData oldData = (PlayerCustomData) oldPlayer;
    PlayerCustomData data = (PlayerCustomData) player;
    data.setCrimsonCovenantRingWasReceived(oldData.isCrimsonCovenantRingWasReceived());
    data.setVoidAmuletLastUse(oldData.getVoidAmuletLastUse());
    // Preserve the amulet's permanent cost across death as well.
    var oldHealth = oldPlayer.getAttribute(Attributes.MAX_HEALTH);
    var health = player.getAttribute(Attributes.MAX_HEALTH);
    if (oldHealth != null && health != null) {
      var ringPenalty = oldHealth.getModifier(HEALTH_MODIFIER_ID);
      if (ringPenalty != null) health.addOrReplacePermanentModifier(ringPenalty);
      var penalty =
          oldHealth.getModifier(com.yori3o.yo_relics.common.item.VoidAmulet.HEALTH_MODIFIER_ID);
      if (penalty != null) health.addOrReplacePermanentModifier(penalty);
    }
    player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
  }

  public static void tickAbilities(net.minecraft.server.MinecraftServer server) {
    for (ServerPlayer player : server.getPlayerList().getPlayers())
      com.yori3o.yo_relics.common.server.AbilityState.tick(player);
  }
}
