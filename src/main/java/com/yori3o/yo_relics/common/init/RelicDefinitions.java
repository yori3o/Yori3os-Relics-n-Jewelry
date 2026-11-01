package com.yori3o.yo_relics.common.init;

import com.yori3o.yo_relics.common.accessory.RelicDefinition;
import com.yori3o.yo_relics.common.accessory.RelicDefinition.Bonus;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Code-defined descriptions, with no datapack loading or item subclasses for individual stat
 * bonuses.
 */
public final class RelicDefinitions {
  private RelicDefinitions() {}

  public static final RelicDefinition NETHERITE_RING =
      new RelicDefinition(
          SoundEvents.ARMOR_EQUIP_IRON,
          null,
          List.of(
              new Bonus(
                  "yo_relics/armor_netherite_ring",
                  Attributes.ARMOR,
                  rules -> rules.netheriteRingArmorBonus,
                  Operation.ADD_VALUE)));
  public static final RelicDefinition EMERALD_RING =
      new RelicDefinition(
          SoundEvents.ARMOR_EQUIP_IRON,
          null,
          List.of(
              new Bonus(
                  "yo_relics/max_health_emerald_ring",
                  Attributes.MAX_HEALTH,
                  rules -> rules.emeraldRingHealthBonus,
                  Operation.ADD_VALUE)));
  public static final RelicDefinition DIAMOND_RING =
      new RelicDefinition(
          SoundEvents.ARMOR_EQUIP_IRON,
          null,
          List.of(
              new Bonus(
                  "yo_relics/attack_damage_diamond_ring",
                  Attributes.ATTACK_DAMAGE,
                  rules -> rules.diamondRingDamageBonus,
                  Operation.ADD_VALUE)));
  public static final RelicDefinition AMETHYST_RING =
      new RelicDefinition(
          SoundEvents.ARMOR_EQUIP_IRON,
          null,
          List.of(
              new Bonus(
                  "yo_relics/oxygen_bonus_amethyst_ring",
                  Attributes.OXYGEN_BONUS,
                  rules -> rules.amethystRingOxygenBonus,
                  Operation.ADD_VALUE)));
  public static final RelicDefinition QUARTZ_RING =
      new RelicDefinition(
          SoundEvents.ARMOR_EQUIP_IRON,
          null,
          List.of(
              new Bonus(
                  "yo_relics/block_break_speed_quartz_ring",
                  Attributes.BLOCK_BREAK_SPEED,
                  rules -> rules.quartzRingBlockBreakSpeedBonus,
                  Operation.ADD_MULTIPLIED_TOTAL)));
  public static final RelicDefinition GOLDEN_AGLET =
      new RelicDefinition(
          SoundEvents.ARMOR_EQUIP_IRON,
          null,
          List.of(
              new Bonus(
                  "yo_relics/movement_speed_golden_aglet",
                  Attributes.MOVEMENT_SPEED,
                  rules -> rules.goldenAgletSpeedBonus,
                  Operation.ADD_MULTIPLIED_BASE)));
  public static final RelicDefinition AMETHYST_AGLET =
      new RelicDefinition(
          SoundEvents.ARMOR_EQUIP_IRON,
          null,
          List.of(
              new Bonus(
                  "yo_relics/amethyst_aglet_safe_fall_distance",
                  Attributes.SAFE_FALL_DISTANCE,
                  rules -> rules.amethystAgletSafeFallDistanceBonus,
                  Operation.ADD_VALUE)));
  public static final RelicDefinition NETHERITE_SHIELD =
      new RelicDefinition(
          SoundEvents.ARMOR_EQUIP_NETHERITE,
          "item.yo_relics.netherite_shield.desc",
          List.of(
              new Bonus(
                  "yo_relics/knockback_resistance_netherite_shield",
                  Attributes.KNOCKBACK_RESISTANCE,
                  rules -> rules.netheriteShieldKnockbackResistanceBonus,
                  Operation.ADD_VALUE),
              new Bonus(
                  "yo_relics/armor_netherite_shield",
                  Attributes.ARMOR,
                  rules -> rules.netheriteShieldArmorBonus,
                  Operation.ADD_VALUE)));
}
