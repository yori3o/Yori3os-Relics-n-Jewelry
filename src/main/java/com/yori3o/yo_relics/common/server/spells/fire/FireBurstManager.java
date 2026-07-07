package com.yori3o.yo_relics.common.server.spells.fire;


import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;



public class FireBurstManager {

    private static final List<FireBurstInstance> INSTANCES = new ArrayList<>();

    public static void add(ServerPlayer player) {
        INSTANCES.add(new FireBurstInstance(player.position()));
        player.level().sendParticles(ParticleTypes.LAVA,
                player.position().x, player.position().y, player.position().z,
                4,
                0.1, 0.1, 0.1, // разброс
                0.01); // движение в сторону
    }

    public static void tick(ServerLevel level) {
        Iterator<FireBurstInstance> it = INSTANCES.iterator();

        while (it.hasNext()) {
            FireBurstInstance inst = it.next();

            inst.age++;

            spawnRing(level, inst.pos, inst.age);

            if (inst.age >= 15) { // длительность эффекта
                it.remove();
            }
        }
    }

    private static void spawnRing(ServerLevel level, Vec3 center, int age) {
        double radius = age * 0.31;
        int count = 15 + age * 6;

        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2 * i) / count;

            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            double y = center.y + 0.1;

            level.sendParticles(ParticleTypes.FLAME,
                    x, y, z,
                    1,
                    0.014, 0.014, 0.014, // разброс
                    0.0038); // движение в сторону
        }
    }
}
