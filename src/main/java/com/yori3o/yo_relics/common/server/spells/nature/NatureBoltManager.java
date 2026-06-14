package com.yori3o.yo_relics.common.server.spells.nature;


import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;



public class NatureBoltManager {

    private static final List<NatureBoltInstance> INSTANCES = new ArrayList<>();

    public static void add(ServerPlayer player) {
        Vec3 start = player.position().add(0, 0.1, 0);
        Vec3 dir = player.getLookAngle();

        INSTANCES.add(new NatureBoltInstance(start, dir));

        spawnStartCircle(player.level(), start);
    }

    public static void tick(ServerLevel level) {
        Iterator<NatureBoltInstance> it = INSTANCES.iterator();

        while (it.hasNext()) {
            NatureBoltInstance inst = it.next();
            inst.age++;

            spawnNatureBolt(level, inst);

            if (inst.age >= 16) {
                it.remove();
            }
        }
    }

    // -----------------------------
    // 1) КРУГ У НОГ ИГРОКА
    // -----------------------------
    private static void spawnStartCircle(ServerLevel level, Vec3 center) {
        double radius = 0.6;
        int count = 15;

        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2 * i) / count;

            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            double y = center.y + 0.05;

            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    x, y, z,
                    1,
                    0.02, 0.01, 0.02,
                    0.01);
        }
    }

    // -----------------------------
    // 2) МОЛНИЯ / КОРНИ ВПЕРЁД
    // -----------------------------
    private static void spawnNatureBolt(ServerLevel level, NatureBoltInstance inst) {

        int maxAge = 16;
        double range = 10.0;

        double progress = (double) inst.age / maxAge;
        double currentLength = range * progress;

        int segments = (int) (currentLength * 5); // плотность сегментов
        if (segments < 4) segments = 4;

        Vec3 start = inst.startPos.add(0, 1.0, 0); // чтобы начиналось от рук/груди
        Vec3 dir = inst.direction;

        // боковые оси относительно направления
        Vec3 right = dir.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = right.cross(dir).normalize();

        for (int i = 0; i < segments; i++) {
            double t = (double) i / segments;
            double dist = t * currentLength;

            // базовая точка по прямой
            Vec3 base = start.add(dir.scale(dist));

            // "неровность" (молния/корни)
            double chaos = (1.0 - t) * 0.4 + 0.05;

            double offsetR = (level.getRandom().nextDouble() - 0.5) * chaos;
            double offsetU = (level.getRandom().nextDouble() - 0.5) * chaos * 0.7;

            Vec3 finalPos = base
                    .add(right.scale(offsetR))
                    .add(up.scale(offsetU));

            // основные частицы
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    finalPos.x, finalPos.y, finalPos.z,
                    1,
                    0.02, 0.02, 0.02,
                    0.0);

            // маленькие "искры"
            if (level.getRandom().nextFloat() < 0.3f) {
                level.sendParticles(ParticleTypes.COMPOSTER,
                        finalPos.x, finalPos.y, finalPos.z,
                        1,
                        0.06, 0.06, 0.06,
                        0.02);
            }

            // шанс сделать боковую ветку (как корень)
            if (level.getRandom().nextFloat() < 0.08f) {
                spawnBranch(level, finalPos, right, up);
            }
        }
    }

    private static void spawnBranch(ServerLevel level, Vec3 origin, Vec3 right, Vec3 up) {
        int branchSegments = 5 + level.getRandom().nextInt(4);

        Vec3 branchDir = right.scale((level.getRandom().nextBoolean() ? 1 : -1) * (0.3 + level.getRandom().nextDouble() * 0.7))
                .add(up.scale((level.getRandom().nextDouble() - 0.3) * 0.6))
                .normalize();

        for (int i = 0; i < branchSegments; i++) {
            Vec3 p = origin.add(branchDir.scale(i * 0.25));

            /*level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    p.x, p.y, p.z,
                    1,
                    0.02, 0.02, 0.02,
                    0.0);*/
            level.sendParticles(ParticleTypes.COMPOSTER,
                        p.x, p.y, p.z,
                        1,
                        0.06, 0.06, 0.06,
                        0.02);
        }
    }
}
