package com.yori3o.yo_relics.common.server;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class RageServerHandler {

  public static final Identifier SPEED_MODIFIER_ID =
      Identifier.fromNamespaceAndPath("yo_relics", "movement_speed_rage");

  public static final Identifier DAMAGE_MODIFIER_ID =
      Identifier.fromNamespaceAndPath("yo_relics", "attack_damage_rage");

  public static final Identifier ARMOR_MODIFIER_ID =
      Identifier.fromNamespaceAndPath("yo_relics", "resistance_rage");

  public static void activeRageForPlayer(Player player) {
    var rules = com.yori3o.yo_relics.common.config.GameRules.server();
    set(
        player,
        Attributes.MOVEMENT_SPEED,
        SPEED_MODIFIER_ID,
        rules.rageSpeedBonus,
        Operation.ADD_MULTIPLIED_TOTAL);
    set(
        player,
        Attributes.ATTACK_DAMAGE,
        DAMAGE_MODIFIER_ID,
        rules.rageDamageBonus,
        Operation.ADD_MULTIPLIED_TOTAL);
    set(player, Attributes.ARMOR, ARMOR_MODIFIER_ID, rules.rageArmorBonus, Operation.ADD_VALUE);
  }

  private static void set(
      Player player,
      net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
      Identifier id,
      double value,
      Operation operation) {
    var instance = player.getAttribute(attribute);
    if (instance == null) return;
    var modifier = new AttributeModifier(id, value, operation);
    if (!modifier.equals(instance.getModifier(id))) {
      instance.removeModifier(id);
      instance.addTransientModifier(modifier);
    }
  }

  public static void stopRageForPlayer(Player player) {
    player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED_MODIFIER_ID);
    player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(DAMAGE_MODIFIER_ID);
    player.getAttribute(Attributes.ARMOR).removeModifier(ARMOR_MODIFIER_ID);
  }
}
