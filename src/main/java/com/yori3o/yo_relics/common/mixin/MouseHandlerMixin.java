package com.yori3o.yo_relics.common.mixin;

import com.yori3o.yo_relics.common.client.SpellMenu;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
  @Inject(method = "onScroll(JDD)V", at = @At("HEAD"), cancellable = true)
  private void yo_relics$selectSpell(
      long window, double horizontal, double vertical, CallbackInfo ci) {
    if (SpellMenu.scroll(vertical)) ci.cancel();
  }
}
