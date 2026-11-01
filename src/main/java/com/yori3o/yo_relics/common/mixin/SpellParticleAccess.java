package com.yori3o.yo_relics.common.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Used only on our icicle particles, never on ambient snow or other mods' particles. */
@Mixin(Particle.class)
public interface SpellParticleAccess {
  @Accessor("gravity")
  void yo_relics$setGravity(float gravity);
}
