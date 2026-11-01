package com.yori3o.yo_relics.common.accessory;

import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.util.OptionalAttributes;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;

/** Conditional bonuses must not depend on an accessory library's equipment cache. */
public final class DynamicRelicModifiers {
  private DynamicRelicModifiers() {}

  public static void update(LivingEntity entity, Item item) {
    if (entity.level().isClientSide()) return;
    forEachModifier(entity, item, (attribute, modifier) -> set(entity, attribute, modifier));
  }

  /** Shared calculation for server bonuses and client item previews; never mutates the entity. */
  public static void forEachModifier(
      LivingEntity entity, Item item, BiConsumer<Holder<Attribute>, AttributeModifier> out) {
    if (item != ItemRegistry.SUN_AMULET.get()
        && item != ItemRegistry.ANCIENT_WISDOM.get()
        && item != ItemRegistry.FALLEN_ARCHER_QUIVER.get()) return;
    boolean hardMode = Equipment.of(entity).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING.get());
    var config = com.yori3o.yo_relics.common.config.GameRules.forLevel(entity.level());
    if (item == ItemRegistry.SUN_AMULET.get()) {
      emit(
          out,
          AttributeRegistry.SPELL_DAMAGE,
          "sun_amulet/damage",
          hardMode ? config.sunAmuletSpellDamageBonus : 0);
    } else if (item == ItemRegistry.ANCIENT_WISDOM.get()) {
      emit(
          out,
          AttributeRegistry.SPELL_COOLDOWN,
          "ancient_wisdom/cooldown",
          hardMode ? config.ancientWisdomSpellCooldown : 0);
    } else if (item == ItemRegistry.FALLEN_ARCHER_QUIVER.get()) {
      emit(
          out,
          OptionalAttributes.find("ranged_damage"),
          "quiver/damage",
          config.fallenArcherQuiverDamageBonus * (hardMode ? 1.5 : 1));
      emit(
          out,
          OptionalAttributes.find("stealth"),
          "quiver/stealth",
          hardMode ? config.fallenArcherQuiverStealthBonus : 0);
    }
  }

  public static void clear(LivingEntity entity, Item item) {
    if (entity.level().isClientSide()) return;
    if (item == ItemRegistry.SUN_AMULET.get()) {
      set(entity, AttributeRegistry.SPELL_DAMAGE, "sun_amulet/damage", 0);
    } else if (item == ItemRegistry.ANCIENT_WISDOM.get()) {
      set(entity, AttributeRegistry.SPELL_COOLDOWN, "ancient_wisdom/cooldown", 0);
    } else if (item == ItemRegistry.FALLEN_ARCHER_QUIVER.get()) {
      set(entity, OptionalAttributes.find("ranged_damage"), "quiver/damage", 0);
      set(entity, OptionalAttributes.find("stealth"), "quiver/stealth", 0);
    }
  }

  private static void set(
      LivingEntity entity, Holder<Attribute> attribute, String path, double amount) {
    set(entity, attribute, modifier(path, amount));
  }

  private static AttributeModifier modifier(String path, double amount) {
    return new AttributeModifier(
        Identifier.fromNamespaceAndPath("yo_relics", "dynamic/" + path),
        amount,
        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
  }

  private static void emit(
      BiConsumer<Holder<Attribute>, AttributeModifier> out,
      Holder<Attribute> attribute,
      String path,
      double amount) {
    if (attribute != null) out.accept(attribute, modifier(path, amount));
  }

  private static void set(
      LivingEntity entity, Holder<Attribute> attribute, AttributeModifier modifier) {
    if (attribute == null) return;
    var instance = entity.getAttribute(attribute);
    if (instance == null) return;
    var id = modifier.id();
    double amount = modifier.amount();
    var previous = instance.getModifier(id);
    if (!Double.isFinite(amount) || amount == 0) {
      if (previous != null) instance.removeModifier(id);
    } else if (previous == null || Double.compare(previous.amount(), amount) != 0) {
      if (previous != null) instance.removeModifier(id);
      instance.addTransientModifier(modifier);
    }
  }
}
