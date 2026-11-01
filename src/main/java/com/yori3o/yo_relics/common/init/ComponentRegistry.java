package com.yori3o.yo_relics.common.init;

import com.mojang.serialization.Codec;
import com.yori3o.yo_relics.common.spell.SpellId;
import com.yori3o.yo_relics.impl.PlatformRegistries;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

/** Spell grants belong to the item stack; damage and cooldown remain entity attributes. */
public final class ComponentRegistry {
  private static final Codec<List<SpellId>> SPELL_LIST_CODEC =
      SpellId.CODEC.listOf(0, SpellId.values().length)
          .xmap(values -> values.stream().distinct().toList(), List::copyOf);

  public static final Supplier<DataComponentType<List<SpellId>>> SPELLS =
      PlatformRegistries.component(
          Identifier.fromNamespaceAndPath("yo_relics", "spells"),
          () -> DataComponentType.<List<SpellId>>builder()
              .persistent(SPELL_LIST_CODEC)
              .networkSynchronized(ByteBufCodecs.fromCodec(SPELL_LIST_CODEC))
              .build());

  private ComponentRegistry() {}

  public static void register() {}
}
