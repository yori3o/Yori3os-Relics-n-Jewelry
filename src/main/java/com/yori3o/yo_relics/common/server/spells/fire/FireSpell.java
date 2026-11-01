package com.yori3o.yo_relics.common.server.spells.fire;

import com.yori3o.yo_relics.common.server.damagesource.DamageTypes;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class FireSpell {

  public static void fireEntitiesAround(Player player, float damage) {
    final double RADIUS = 5.5;

    AABB box = player.getBoundingBox().inflate(RADIUS);

    List<LivingEntity> targets =
        player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());

    for (LivingEntity entity : targets) {

      if (entity.getFirstPassenger() == player) continue;

      if (entity.distanceTo(player) <= RADIUS) {

        if (com.yori3o.yo_relics.common.server.ServerDamage.spell(
            entity,
            player.damageSources().source(DamageTypes.YO_RELICS_FIRE_SPELL, player),
            damage,
            com.yori3o.yo_relics.common.spell.SpellId.FIRE)) {
          entity.setRemainingFireTicks(Math.max(80, entity.getRemainingFireTicks()));
        }
      }
    }
  }
}
