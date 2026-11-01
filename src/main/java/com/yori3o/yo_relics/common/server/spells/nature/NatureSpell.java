package com.yori3o.yo_relics.common.server.spells.nature;

import com.yori3o.yo_relics.common.server.damagesource.DamageTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class NatureSpell {

  public static void poisonEntitiesAround(ServerPlayer player, float damage) {
    double range = 10;
    double radius = 1.5;

    for (LivingEntity entity :
        player
            .level()
            .getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range))) {
      if (entity == player) continue;

      if (entity.getFirstPassenger() == player) continue;

      if (isInNatureCylinder(player, entity, range, radius)) {

        if (com.yori3o.yo_relics.common.server.ServerDamage.spell(
            entity,
            player.damageSources().source(DamageTypes.YO_RELICS_NATURE_SPELL, player),
            damage,
            com.yori3o.yo_relics.common.spell.SpellId.NATURE)) {
          entity.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0, false, true));
        }
      }
    }
  }

  public static boolean isInNatureCylinder(
      ServerPlayer player, LivingEntity target, double range, double radius) {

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
