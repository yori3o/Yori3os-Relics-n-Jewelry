package com.yori3o.yo_relics.common.mixin;

import com.yori3o.yo_relics.common.client.ClientSpellLights;
import com.yori3o.yo_relics.common.util.SpellLightView;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientLevel.class)
public abstract class SpellClientLevelMixin implements SpellLightView {
  @Override
  public int yo_relics$spellLight(long position) {
    return ClientSpellLights.emission((ClientLevel) (Object) this, position);
  }
}
