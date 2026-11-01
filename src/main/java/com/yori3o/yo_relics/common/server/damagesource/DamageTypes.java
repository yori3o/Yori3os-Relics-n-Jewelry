package com.yori3o.yo_relics.common.server.damagesource;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class DamageTypes {

  public static final ResourceKey<DamageType> YO_RELICS_FIRE_SPELL =
      ResourceKey.create(
          Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("yo_relics", "fire_spell"));

  public static final ResourceKey<DamageType> YO_RELICS_FROSTY_SPELL =
      ResourceKey.create(
          Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("yo_relics", "frosty_spell"));

  public static final ResourceKey<DamageType> YO_RELICS_NATURE_SPELL =
      ResourceKey.create(
          Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("yo_relics", "nature_spell"));
}
