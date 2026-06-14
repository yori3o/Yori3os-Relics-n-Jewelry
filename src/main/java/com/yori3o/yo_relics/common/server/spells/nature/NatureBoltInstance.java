package com.yori3o.yo_relics.common.server.spells.nature;


import net.minecraft.world.phys.Vec3;



public class NatureBoltInstance {
    public final Vec3 startPos;
    public final Vec3 direction;
    public int age = 0;

    public NatureBoltInstance(Vec3 startPos, Vec3 direction) {
        this.startPos = startPos;
        this.direction = direction.normalize();
    }
}
