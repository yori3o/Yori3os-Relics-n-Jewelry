package com.yori3o.yo_relics.common.spell;

import com.yori3o.yo_relics.common.accessory.Equipment;
import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.init.ComponentRegistry;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public final class Spells {
  private Spells() {}

  public static List<SpellId> available(LivingEntity entity) {
    var available = EnumSet.noneOf(SpellId.class);
    for (var stack : Equipment.of(entity).stacks())
      available.addAll(stack.getOrDefault(ComponentRegistry.SPELLS.get(), List.of()));
    return List.copyOf(available);
  }

  public static double damage(LivingEntity entity, SpellId spell) {
    return Math.clamp(
        apply(
            apply(
                spell.baseDamage(GameRules.forLevel(entity.level())),
                entity.getAttribute(spell.damageAttribute())),
            entity.getAttribute(AttributeRegistry.SPELL_DAMAGE)),
        0,
        1024);
  }

  public static int cooldown(LivingEntity entity, SpellId spell) {
    double seconds =
        apply(
            apply(
                spell.baseCooldown(GameRules.forLevel(entity.level())),
                entity.getAttribute(spell.cooldownAttribute())),
            entity.getAttribute(AttributeRegistry.SPELL_COOLDOWN));
    return (int) Math.clamp(Math.round(seconds * 20), 1, 20480);
  }

  /**
   * Evaluate vanilla attribute operations around this spell's base without mutating shared
   * attributes.
   */
  public static double apply(double base, AttributeInstance attribute) {
    if (attribute == null) return base;
    double value = base + attribute.getBaseValue();
    for (var modifier : attribute.getModifiers())
      if (modifier.operation() == Operation.ADD_VALUE) value += modifier.amount();
    double added = value;
    for (var modifier : attribute.getModifiers())
      if (modifier.operation() == Operation.ADD_MULTIPLIED_BASE) added += value * modifier.amount();
    for (var modifier : attribute.getModifiers())
      if (modifier.operation() == Operation.ADD_MULTIPLIED_TOTAL) added *= 1 + modifier.amount();
    return Double.isFinite(added) ? added : base;
  }
}
