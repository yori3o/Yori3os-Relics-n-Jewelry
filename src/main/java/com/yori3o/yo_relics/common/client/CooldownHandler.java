package com.yori3o.yo_relics.common.client;


import com.yori3o.yo_relics.common.config.CommonConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;



public class CooldownHandler {

    public static boolean dashBarActive = false;
    public static boolean voidBarActive = false;
    public static boolean spellBarActive = false;

    public static long dashCooldown = -9999;
    public static int dashLastCooldown = 0;
    
    public static long voidAmuletLastUse = -9999;
    
    public static long spellLastUse = -9999;
    public static int spellLastCooldown = 0;


    public static float getDashCooldownLeft(boolean percent) {
        LocalPlayer player = Minecraft.getInstance().player;
        long lastUse = dashCooldown;
        if (dashLastCooldown == 0) return -1;
        if (percent) {
            return 1f - ((player.level().getGameTime() - lastUse) / (float)dashLastCooldown);
        } else {
            return (dashLastCooldown - (player.level().getGameTime() - lastUse)) / 20f;
        }
    }

    public static float getVoidCooldownLeft(boolean percent) {
        LocalPlayer player = Minecraft.getInstance().player;
        long lastUse = voidAmuletLastUse;
        if (percent) {
            return 1f - ((player.level().getGameTime() - lastUse) / (float)(CommonConfig.HANDLER.instance().voidAmuletCooldown * 20));
        } else {
            return (CommonConfig.HANDLER.instance().voidAmuletCooldown * 20 - (player.level().getGameTime() - lastUse)) / 20f;
        }
    }

    public static float getSpellCooldownLeft(boolean percent) {
        LocalPlayer player = Minecraft.getInstance().player;
        long lastUse = spellLastUse;
        if (percent) {
            return 1f - ((player.level().getGameTime() - lastUse) / (float)spellLastCooldown);
        } else {
            return (spellLastCooldown - (player.level().getGameTime() - lastUse)) / 20f;
        }
    }

}