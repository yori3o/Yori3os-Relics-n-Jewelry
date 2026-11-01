package com.yori3o.yo_relics.common.spell;

import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.util.StringRepresentable;

/**
 * Code-defined spell identities; books compose these rather than subclassing spell implementations.
 */
public enum SpellId implements StringRepresentable {
  FIRE("fire"),
  FROSTY("frosty"),
  NATURE("nature");
  public static final Codec<SpellId> CODEC = StringRepresentable.fromEnum(SpellId::values);
  private final String id;

  SpellId(String id) {
    this.id = id;
  }

  public String id() {
    return id;
  }

  @Override
  public String getSerializedName() {
    return id;
  }

  public String translationKey() {
    return "spell.yo_relics." + id;
  }

  public Holder<Attribute> damageAttribute() {
    return switch (this) {
      case FIRE -> AttributeRegistry.FIRE_SPELL_DAMAGE;
      case FROSTY -> AttributeRegistry.FROSTY_SPELL_DAMAGE;
      case NATURE -> AttributeRegistry.NATURE_SPELL_DAMAGE;
    };
  }

  public Holder<Attribute> cooldownAttribute() {
    return switch (this) {
      case FIRE -> AttributeRegistry.FIRE_SPELL_COOLDOWN;
      case FROSTY -> AttributeRegistry.FROSTY_SPELL_COOLDOWN;
      case NATURE -> AttributeRegistry.NATURE_SPELL_COOLDOWN;
    };
  }

  public int baseDamage(GameRules.Snapshot rules) {
    return switch (this) {
      case FIRE -> rules.fireSpellDamage;
      case FROSTY -> rules.frostySpellDamage;
      case NATURE -> rules.natureSpellDamage;
    };
  }

  public int baseCooldown(GameRules.Snapshot rules) {
    return switch (this) {
      case FIRE -> rules.fireSpellCooldown;
      case FROSTY -> rules.frostySpellCooldown;
      case NATURE -> rules.natureSpellCooldown;
    };
  }

  public int xpCost(GameRules.Snapshot rules) {
    return switch (this) {
      case FIRE -> rules.fireSpellXpCost;
      case FROSTY -> rules.frostySpellXpCost;
      case NATURE -> rules.natureSpellXpCost;
    };
  }
}
