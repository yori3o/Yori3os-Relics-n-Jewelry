package com.yori3o.yo_relics.common.mixin;

import com.yori3o.yo_relics.common.client.RageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerClientMixin {
  @Inject(method = "attack", at = @At("HEAD"))
  private void attack(Entity target, CallbackInfo ci) {
    if ((Object) this == Minecraft.getInstance().player
        && target instanceof Monster
        && target.level() instanceof ClientLevel level) RageHandler.playerAttack(level);
  }

  @Inject(method = "animateHurt", at = @At("TAIL"))
  private void hurt(float angle, CallbackInfo ci) {
    if ((Object) this == Minecraft.getInstance().player && Minecraft.getInstance().level != null)
      RageHandler.playerDamageTaken(Minecraft.getInstance().level);
  }
}
