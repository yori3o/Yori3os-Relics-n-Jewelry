package com.yori3o.yo_relics.common.mixin;

import com.yori3o.yo_relics.common.util.SpellLightView;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.BlockLightEngine;
import net.minecraft.world.level.lighting.BlockLightSectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Server-safe hook: only explicit overlay views can supply extra emission. */
@Mixin(BlockLightEngine.class)
public abstract class SpellBlockLightMixin {
  @Unique private SpellLightView yo_relics$lightView;

  @Inject(
      method =
          "<init>(Lnet/minecraft/world/level/chunk/LightChunkGetter;Lnet/minecraft/world/level/lighting/BlockLightSectionStorage;)V",
      at = @At("TAIL"))
  private void yo_relics$bindLightView(
      LightChunkGetter source, BlockLightSectionStorage storage, CallbackInfo ci) {
    if (source.getLevel() instanceof SpellLightView view) yo_relics$lightView = view;
  }

  @Inject(method = "getEmission", at = @At("RETURN"), cancellable = true)
  private void yo_relics$localEmission(
      long position, BlockState state, CallbackInfoReturnable<Integer> ci) {
    if (yo_relics$lightView != null)
      ci.setReturnValue(
          Math.max(
              ci.getReturnValueI(),
              Math.clamp(yo_relics$lightView.yo_relics$spellLight(position), 0, 15)));
  }
}
