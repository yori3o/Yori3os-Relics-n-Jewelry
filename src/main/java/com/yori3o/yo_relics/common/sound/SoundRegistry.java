package com.yori3o.yo_relics.common.sound;

import com.yori3o.yo_relics.impl.PlatformSoundRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class SoundRegistry {

  public static final SoundEvent DASH =
      SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("yo_relics", "dash"));
  public static final SoundEvent RAGE_FILLED =
      SoundEvent.createVariableRangeEvent(
          Identifier.fromNamespaceAndPath("yo_relics", "rage_filled"));
  public static final SoundEvent RAGE_USED =
      SoundEvent.createVariableRangeEvent(
          Identifier.fromNamespaceAndPath("yo_relics", "rage_used"));
  public static final SoundEvent CRIMSON_COVENANT_RING_EQUIPPED =
      SoundEvent.createVariableRangeEvent(
          Identifier.fromNamespaceAndPath("yo_relics", "crimson_covenant_ring_equipped"));

  public static void register() {
    PlatformSoundRegistry.registerSound(DASH.location(), DASH);
    PlatformSoundRegistry.registerSound(RAGE_FILLED.location(), RAGE_FILLED);
    PlatformSoundRegistry.registerSound(RAGE_USED.location(), RAGE_USED);
    PlatformSoundRegistry.registerSound(
        CRIMSON_COVENANT_RING_EQUIPPED.location(), CRIMSON_COVENANT_RING_EQUIPPED);
  }
}
