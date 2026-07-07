package com.yori3o.yo_relics.common.client;


import com.yori3o.yo_relics.common.network.ClientSender;
import com.yori3o.yo_relics.common.sound.SoundRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;



public class RageHandler {

    public static boolean rageActive = true; // this means whether the player has such an ability at all
    
    public static boolean rageBarActive = false;
    public static boolean fillSoundPlayed = false;

    public static boolean usingRage = false;

    public static float rageBarFillAmount = 0f; // from 0 to 1
    public static float ragePoints = 0f; // from 0 to many
    public static float maxRagePoints = 1200f; // exactly

    public static boolean isInCombat = false;
    public static boolean delayBeforeDecrease = false;
    
    public static long lastAttackTick = -9999; // -9999 base value so that rage doesn't start to increase at the very beginning of the game
    public static long lastDamageTakenTick = -9999; // same

    public static final int requiredAttackInterval = 300;
    public static final int requiredDamageTakenInterval = 900;
    
    public static final int delayBeforeDecreaseInterval = 600;
    
    public static final float rageCostModifier = 4.5f; // the more - the shorter the duration of rage




    public static void updateBarFillAmount() {
        rageBarFillAmount = Math.clamp(ragePoints / maxRagePoints, 0f, 1f);
        if (rageBarFillAmount > 0f) {
            WidgetsHandler.setActiveRageWidget(true);
            if (rageBarFillAmount == 1f) {
                if (!fillSoundPlayed) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundRegistry.RAGE_FILLED, 1F));
                    fillSoundPlayed = true; 
                }
            } else {  
                fillSoundPlayed = false; 
            }
        } else {
            WidgetsHandler.setActiveRageWidget(false);
        }
    }

    public static void tick(ClientLevel level) {
        if (rageActive) {
            if (usingRage) {
                if (ragePoints >= rageCostModifier) {
                    ragePoints -= rageCostModifier;
                } else {
                    usingRage = false;
                }
            } else {

                long tick = level.getGameTime();

                boolean attackRecently = (tick - lastAttackTick) < requiredAttackInterval;
                boolean damageTakenRecently = (tick - lastDamageTakenTick) < requiredDamageTakenInterval;

                isInCombat = attackRecently && damageTakenRecently;

                boolean attackDelayRecently = (tick - lastAttackTick) < requiredAttackInterval + delayBeforeDecreaseInterval;
                boolean damageTakenDelayRecently = (tick - lastDamageTakenTick) < requiredDamageTakenInterval + delayBeforeDecreaseInterval;

                delayBeforeDecrease = attackDelayRecently && damageTakenDelayRecently;

                if (isInCombat) {
                    if (ragePoints < maxRagePoints) ragePoints++;
                } else {
                    if (!delayBeforeDecrease) {
                        if (ragePoints > 0) ragePoints--;
                    }
                }
            }

            updateBarFillAmount();
        }
    }


    public static void playerAttack(ClientLevel level) {
        lastAttackTick = level.getGameTime();
    }

    public static void playerDamageTaken(ClientLevel level) {
        lastDamageTakenTick = level.getGameTime();
    }

    

    public static void useRageIfPossible() {
        if (ragePoints > rageCostModifier) {
            if (ragePoints >= (maxRagePoints * 0.99)) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundRegistry.RAGE_USED, 1F));
                ClientSender.rageUsed((int)((maxRagePoints / rageCostModifier) * Math.clamp(ragePoints / maxRagePoints, 0f, 1f)));
                usingRage = true;
            }
        }
    }

    public static void clearData() {
        rageActive = false;
        usingRage = false;
        ragePoints = 0f;
        isInCombat = false;
        delayBeforeDecrease = false;
        lastAttackTick = -9999;
        lastDamageTakenTick = -9999;

        updateBarFillAmount();

    }

}