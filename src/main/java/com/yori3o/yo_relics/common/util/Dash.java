package com.yori3o.yo_relics.common.util;


import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;



public class Dash {

    public static boolean applyDashImpulse(LivingEntity player, float strength) {
        Vec3 dir = getMovementInputVector(player);

        if (dir == Vec3.ZERO) {
            return false;
        }

        Vec3 oldV = player.getDeltaMovement();

        Vec3 dash = dir.scale(strength);

        double newX = max(oldV.x, dash.x);
        double newZ = max(oldV.z, dash.z);

        player.setDeltaMovement(
            newX,
            oldV.y,
            newZ
        );

        return true;
    }

    private static final Vec3 getMovementInputVector(LivingEntity player) {
        float forward = player.zza; // W/S
        float strafe = player.xxa;  // A/D

        if (forward == 0 && strafe == 0) {
            return Vec3.ZERO;
        }

        float yaw = player.getYRot();
        float rad = yaw * ((float) Math.PI / 180F);

        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        double x = (double)(strafe * cos - forward * sin);
        double z = (double)(forward * cos + strafe * sin);

        return new Vec3(x, 0, z).normalize();
    }
    

    private static final double max(double a, double b) {
        if (a >= 0) {
            return Math.max(a, b);
        } else {
            return Math.min(a, b); 
        }
    }

}