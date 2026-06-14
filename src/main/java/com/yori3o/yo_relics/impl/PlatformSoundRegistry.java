package com.yori3o.yo_relics.impl;


import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;



public class PlatformSoundRegistry {

    public static void registerSound(SoundEvent event) {
        Registry.register(BuiltInRegistries.SOUND_EVENT, event.location(), event);
    }
    
}
