package com.yori3o.yo_relics.common.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class Dash {

  public static boolean applyDashImpulse(LivingEntity player, float strength) {
    return applyDashImpulse(player, strength, player.zza, player.xxa);
  }

  public static boolean applyDashImpulse(
      LivingEntity player, float strength, float forward, float strafe) {
    Vec3 dir = getMovementInputVector(player, forward, strafe);

    if (dir == Vec3.ZERO) {
      return false;
    }

    Vec3 oldV = player.getDeltaMovement();

    Vec3 dash = dir.scale(strength);

    double newX = AbilityRules.directionalSpeed(oldV.x, dash.x);
    double newZ = AbilityRules.directionalSpeed(oldV.z, dash.z);

    player.setDeltaMovement(newX, oldV.y, newZ);

    return true;
  }

  private static final Vec3 getMovementInputVector(
      LivingEntity player, float forward, float strafe) {

    if (forward == 0 && strafe == 0) {
      return Vec3.ZERO;
    }

    float yaw = player.getYRot();
    float rad = yaw * ((float) Math.PI / 180F);

    double sin = Math.sin(rad);
    double cos = Math.cos(rad);

    double x = (double) (strafe * cos - forward * sin);
    double z = (double) (forward * cos + strafe * sin);

    return new Vec3(x, 0, z).normalize();
  }
}
