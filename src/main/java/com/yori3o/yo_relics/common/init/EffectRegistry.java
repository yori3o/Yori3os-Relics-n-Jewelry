package com.yori3o.yo_relics.common.init;


import com.yori3o.yo_relics.common.effect.*;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;



public class EffectRegistry {


    public static final Holder<MobEffect> FREEZE = register(
        Identifier.fromNamespaceAndPath("yo_relics", "freezing"),
        new FreezingEffect()
    );

    private static Holder<MobEffect> register(Identifier id, MobEffect effect) {
        Holder<MobEffect> registered = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id, effect);

        return registered;
    }
    
    
    public static void register() {}
}
