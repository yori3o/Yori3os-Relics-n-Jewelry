package com.yori3o.yo_relics.common.server.spells.frosty;

import com.yori3o.yo_relics.common.init.EffectRegistry;
import com.yori3o.yo_relics.common.server.damagesource.DamageTypes;
import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class FrostySpell {

  public static void freezeEntitiesAround(Player player, float damage) {
    final double RADIUS = 5.5;

    AABB box = player.getBoundingBox().inflate(RADIUS);

    List<LivingEntity> targets =
        player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());

    for (LivingEntity entity : targets) {

      if (entity.getFirstPassenger() == player) continue;

      if (entity.distanceTo(player) <= RADIUS) {

        if (com.yori3o.yo_relics.common.server.ServerDamage.spell(
            entity,
            player.damageSources().source(DamageTypes.YO_RELICS_FROSTY_SPELL, player),
            damage,
            com.yori3o.yo_relics.common.spell.SpellId.FROSTY)) {
          entity.addEffect(
              new MobEffectInstance(
                  EffectRegistry.FREEZE,
                  160, // Длительность в тиках (20 тиков = 1 секунда)
                  6, // Уровень (0-255)
                  false, // Скрывать ли частицы
                  true));
        }
      }
    }
  }
}
