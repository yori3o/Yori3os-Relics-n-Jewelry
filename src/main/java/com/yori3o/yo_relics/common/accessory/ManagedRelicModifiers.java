package com.yori3o.yo_relics.common.accessory;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;

/** Shared across accessory APIs. Config changes update equipped attributes without re-equipping. */
public final class ManagedRelicModifiers {
  private record Key(Holder<Attribute> attribute, Identifier id) {}

  private static final Map<LivingEntity, Map<Item, Set<Key>>> ACTIVE = new WeakHashMap<>();

  private ManagedRelicModifiers() {}

  public static void update(
      ItemStack stack, AccessorySlot slot, LivingEntity entity, RelicItem item) {
    update(stack, slot, entity, item, true);
  }

  private static void update(
      ItemStack stack,
      AccessorySlot slot,
      LivingEntity entity,
      RelicItem item,
      boolean clampHealth) {
    if (entity.level().isClientSide()) return;
    var next = new HashSet<Key>();
    var id =
        Identifier.fromNamespaceAndPath(
            "yo_relics", "managed/" + BuiltInRegistries.ITEM.getKey(item).getPath() + "/");
    item.collectAttributeModifiers(
        stack,
        slot,
        entity,
        id,
        (attribute, modifier) -> {
          var instance = entity.getAttribute(attribute);
          if (instance == null || !Double.isFinite(modifier.amount())) return;
          next.add(new Key(attribute, modifier.id()));
          var previous = instance.getModifier(modifier.id());
          if (!modifier.equals(previous)) {
            if (previous != null) instance.removeModifier(modifier.id());
            instance.addTransientModifier(modifier);
            if (clampHealth && attribute.equals(Attributes.MAX_HEALTH))
              entity.setHealth(Math.min(entity.getHealth(), entity.getMaxHealth()));
          }
        });
    var byItem = ACTIVE.computeIfAbsent(entity, ignored -> new HashMap<>());
    var previous = byItem.put(item, next);
    if (previous != null)
      for (var key : previous) if (!next.contains(key)) remove(entity, key, clampHealth);
  }

  public static void clear(LivingEntity entity, Item item) {
    if (entity.level().isClientSide()) return;
    var byItem = ACTIVE.get(entity);
    if (byItem == null) return;
    var previous = byItem.remove(item);
    if (previous != null) for (var key : previous) remove(entity, key);
    if (byItem.isEmpty()) ACTIVE.remove(entity);
  }

  /**
   * Remove cloned/stale own modifiers, then rebuild all actually equipped bonuses as one operation.
   */
  public static void rebuild(LivingEntity entity) {
    if (entity.level().isClientSide()) return;
    float health = entity.getHealth();
    ACTIVE.remove(entity);
    for (var instance : entity.getAttributes().getSyncableAttributes()) {
      for (var modifier : List.copyOf(instance.getModifiers())) {
        var id = modifier.id();
        if (id.getNamespace().equals("yo_relics")
            && (id.getPath().startsWith("managed/") || id.getPath().startsWith("dynamic/")))
          instance.removeModifier(id);
      }
    }
    var equipped = Equipment.of(entity);
    for (var item : BuiltInRegistries.ITEM)
      if (item instanceof RelicItem relic) {
        for (var slot : equipped.equipped(item, false)) {
          update(item.getDefaultInstance(), slot, entity, relic, false);
          DynamicRelicModifiers.update(entity, item);
        }
      }
    entity.setHealth(Math.min(health, entity.getMaxHealth()));
  }

  public static void forget(LivingEntity entity) {
    var byItem = ACTIVE.remove(entity);
    if (byItem != null) for (var keys : byItem.values()) for (var key : keys) remove(entity, key);
  }

  private static void remove(LivingEntity entity, Key key) {
    remove(entity, key, true);
  }

  private static void remove(LivingEntity entity, Key key, boolean clampHealth) {
    var instance = entity.getAttribute(key.attribute());
    if (instance != null) {
      instance.removeModifier(key.id());
      if (clampHealth && key.attribute().equals(Attributes.MAX_HEALTH))
        entity.setHealth(Math.min(entity.getHealth(), entity.getMaxHealth()));
    }
  }
}
