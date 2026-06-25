package com.yori3o.yo_relics.common.server.spells.fire;


import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.server.damagesource.DamageTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

 

public class FireSpell {

    public static void fireEntitiesAround(Player player) {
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

                float damage = (float)(/*player.getAttributeValue(AttributeRegistry.FIRE_SPELL_DAMAGE) + */player.getAttributeValue(AttributeRegistry.SPELL_DAMAGE));

                entity.hurtServer((ServerLevel)player.level(), player.damageSources().source(DamageTypes.YO_RELICS_FIRE_SPELL, player), damage);
                entity.setRemainingFireTicks(80);
            }
        }
    }

}