package com.yori3o.yo_relics.common.effect;

import com.yori3o.yo_relics.common.init.EffectRegistry;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class FreezingEffect extends MobEffect {

    public FreezingEffect() {
        super(MobEffectCategory.HARMFUL, 0x9ADFFF);
    }

    @Override
    //? if >=26.1 {
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity entity, int amplifier)
    //? } else {
    /*public boolean applyEffectTick(LivingEntity entity, int amplifier)
    *///? }
    {

        if (entity.getRemainingFireTicks() > 0) {
            entity.extinguishFire();
            entity.setTicksFrozen(0);
            entity.removeEffect(EffectRegistry.FREEZE);
            return false;
        }
        
        entity.isInPowderSnow = true;

        int frozen = entity.getTicksFrozen();
        int max = entity.getTicksRequiredToFreeze();

        if (frozen < max) {
            entity.setTicksFrozen(frozen + 1 + amplifier);
        }

        return true;
    }

    public boolean shouldApplyEffectTickThisTick(int i, int j) {
        return true;
    }
}
