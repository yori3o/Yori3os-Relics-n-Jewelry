package com.yori3o.yo_relics.common.server;

 
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.server.spells.fire.FireBurstManager;
import com.yori3o.yo_relics.common.server.spells.fire.FireSpell;
import com.yori3o.yo_relics.common.server.spells.frosty.FrostyBurstManager;
import com.yori3o.yo_relics.common.server.spells.frosty.FrostySpell;
import com.yori3o.yo_relics.common.server.spells.nature.NatureBoltManager;
import com.yori3o.yo_relics.common.server.spells.nature.NatureSpell;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;



public class SpellHandler {

    public static final String FIRE_SPELL_ID = "fire";
    public static final String FROSTY_SPELL_ID = "frosty";
    public static final String NATURE_SPELL_ID = "nature";



    public static void spellCast(String type, ServerPlayer player) {
        // --------------------------------------------------------------------------------------------------------------------
        if (type.equals(FIRE_SPELL_ID)) {

            // --- experience descend ---
            if (!player.isCreative()) {
                player.giveExperiencePoints(-CommonConfig.HANDLER.instance().fireSpellXpCost);
            }

            // --- sound ---
            player.level().playSound(null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT,
                SoundSource.PLAYERS,
                1.0f,
                0.66f
            );

            // --- spell damage logic ---
            FireSpell.fireEntitiesAround(player);

            // --- draw particles logic ---
            FireBurstManager.add(player);
        // --------------------------------------------------------------------------------------------------------------------
        } else if (type.equals(FROSTY_SPELL_ID)) {

            // --- experience descend ---
            if (!player.isCreative()) {
                player.giveExperiencePoints(-CommonConfig.HANDLER.instance().frostySpellXpCost);
            }

            // --- sound ---
            player.level().playSound(null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT,
                SoundSource.PLAYERS,
                0.93f,
                0.8f
            );

            // --- spell damage logic ---
            FrostySpell.freezeEntitiesAround(player);

            // --- draw particles logic ---
            FrostyBurstManager.add(player);
        // --------------------------------------------------------------------------------------------------------------------
        } else if (type.equals(NATURE_SPELL_ID)) { 

            // --- experience descend ---
            if (!player.isCreative()) {
                player.giveExperiencePoints(-CommonConfig.HANDLER.instance().natureSpellXpCost);
            }

            // --- sound ---
            player.level().playSound(null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT,
                SoundSource.PLAYERS,
                0.90f,
                0.93f
            );

            // --- spell damage logic ---
            NatureSpell.poisonEntitiesAround(player);

            // --- draw particles logic ---
            NatureBoltManager.add(player);
        }
    }


    public static void tick(ServerLevel serverLevel) {
        FireBurstManager.tick(serverLevel);
        FrostyBurstManager.tick(serverLevel);
        NatureBoltManager.tick(serverLevel);
    }

}