package com.yori3o.yo_relics.common.init;

import com.yori3o.yo_relics.common.effect.*;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public class EffectRegistry {

  public static final Holder<MobEffect> FREEZE =
      register(Identifier.fromNamespaceAndPath("yo_relics", "freezing"), new FreezingEffect());

  private static Holder<MobEffect> register(Identifier id, MobEffect effect) {
    Holder<MobEffect> registered = com.yori3o.yo_relics.impl.PlatformRegistries.effect(id, effect);

    return registered;
  }

  public static void register() {}
}
