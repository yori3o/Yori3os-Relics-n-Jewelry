package com.yori3o.yo_relics.common.server.spells.frosty;


import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;



public class FrostyBurstManager {

    private static final List<FrostyBurstInstance> INSTANCES = new ArrayList<>();

    public static void add(ServerPlayer player) {
        INSTANCES.add(new FrostyBurstInstance(player.position()));
        player.level().sendParticles(ParticleTypes.SNOWFLAKE,
                player.position().x, player.position().y + 1, player.position().z,
                8,
                0.2, 0.33, 0.2, // разброс
                0.04); // движение в сторону
    }

    public static void tick(ServerLevel level) {
        Iterator<FrostyBurstInstance> it = INSTANCES.iterator();

        while (it.hasNext()) {
            FrostyBurstInstance inst = it.next();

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

            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    x, y, z,
                    1,
                    0.014, 0.014, 0.014, // разброс
                    0.0038); // движение в сторону
        }
    }
}
