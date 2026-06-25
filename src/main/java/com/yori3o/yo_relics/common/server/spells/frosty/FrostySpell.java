package com.yori3o.yo_relics.common.server.spells.frosty;


import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.init.EffectRegistry;
import com.yori3o.yo_relics.common.server.damagesource.DamageTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;



public class FrostySpell {

    public static void freezeEntitiesAround(Player player) {
        final double RADIUS = 5.5;

        AABB box = player.getBoundingBox().inflate(RADIUS);

        List<LivingEntity> targets = player.level().getEntitiesOfClass(
                LivingEntity.class,
                box,
                e -> e != player && e.isAlive()
        );

        for (LivingEntity entity : targets) {

            if (entity.getFirstPassenger() == player) continue;
            
            if (entity.distanceTo(player) <= RADIUS) {

                float damage = (float)(/*player.getAttributeValue(AttributeRegistry.FROSTY_SPELL_DAMAGE) + */player.getAttributeValue(AttributeRegistry.SPELL_DAMAGE));

                entity.hurtServer((ServerLevel)player.level(), player.damageSources().source(DamageTypes.YO_RELICS_FROSTY_SPELL, player), damage);
                entity.addEffect(new MobEffectInstance(
                    EffectRegistry.FREEZE,
                    160,                  // Длительность в тиках (20 тиков = 1 секунда)
                    6,                    // Уровень (0-255)
                    false,                // Скрывать ли частицы
                    true
                ));
            }
        }
    }

}