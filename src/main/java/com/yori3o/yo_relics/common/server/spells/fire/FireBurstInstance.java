package com.yori3o.yo_relics.common.server.spells.fire;


import net.minecraft.world.phys.Vec3;



public class FireBurstInstance {
    public final Vec3 pos;
    public int age = 0;

    public FireBurstInstance(Vec3 pos) {
        this.pos = pos;
    }
}
