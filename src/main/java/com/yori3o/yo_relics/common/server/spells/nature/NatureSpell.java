package com.yori3o.yo_relics.common.server.spells.nature;


import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.server.damagesource.DamageTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

 

public class NatureSpell {

    public static void poisonEntitiesAround(ServerPlayer player) {
        double range = 10;
        double radius = 1.5;

        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range))) {
            if (entity == player) continue;

            if (entity.getFirstPassenger() == player) continue;

            if (isInNatureCylinder(player, entity, range, radius)) {

                float damage = (float)(/*player.getAttributeValue(AttributeRegistry.NATURE_SPELL_DAMAGE) + */player.getAttributeValue(AttributeRegistry.SPELL_DAMAGE));

                entity.hurtServer((ServerLevel)player.level(), player.damageSources().source(DamageTypes.YO_RELICS_NATURE_SPELL, player), damage);
                entity.addEffect(new MobEffectInstance(
                    MobEffects.POISON,
                    120,
                    0,
                    false,
                    true
                ));
            }
        }
    }


    public static boolean isInNatureBox(ServerPlayer player, LivingEntity target,
                                    double range, double halfWidth, double halfHeight) {

        Vec3 start = player.position().add(0, player.getEyeY() / 1.5f, 0); // точка старта (грудь/глаза)
        Vec3 dir = player.getLookAngle().normalize();

        // оси "вправо" и "вверх" относительно взгляда
        Vec3 right = dir.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = right.cross(dir).normalize();

        Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
        Vec3 rel = targetPos.subtract(start);

        double forward = rel.dot(dir);
        if (forward < 0 || forward > range) return false;

        double side = rel.dot(right);
        if (Math.abs(side) > halfWidth) return false;

        double vertical = rel.dot(up);
        if (Math.abs(vertical) > halfHeight) return false;

        return true;
    }

    public static boolean isInNatureCylinder(ServerPlayer player, LivingEntity target,
                                         double range, double radius) {

        Vec3 start = player.position().add(0, 1.0, 0);
        Vec3 dir = player.getLookAngle().normalize();

        Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
        Vec3 rel = targetPos.subtract(start);

        double forward = rel.dot(dir);
        if (forward < 0 || forward > range) return false;

        // расстояние от точки до оси луча:
        Vec3 projected = dir.scale(forward);
        Vec3 perpendicular = rel.subtract(projected);

        return perpendicular.lengthSqr() <= radius * radius;
    }




}