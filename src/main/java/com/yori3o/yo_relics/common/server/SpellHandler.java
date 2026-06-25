package com.yori3o.yo_relics.common.server;

 
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.server.spells.fire.FireBurstManager;
import com.yori3o.yo_relics.common.server.spells.fire.FireSpell;
import com.yori3o.yo_relics.common.server.spells.frosty.FrostyBurstManager;
import com.yori3o.yo_relics.common.server.spells.frosty.FrostySpell;
import com.yori3o.yo_relics.common.server.spells.nature.NatureBoltManager;
import com.yori3o.yo_relics.common.server.spells.nature.NatureSpell;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;



public class SpellHandler {

    public static final String FIRE_SPELL_ID = "fire";
    public static final String FROSTY_SPELL_ID = "frosty";
    public static final String NATURE_SPELL_ID = "nature";



    public static void spellCast(String type, ServerPlayer player) {

        int spellXpCost = 0;
        float soundVolume = 0f, soundPitch = 0f;

        if (type.equals(FIRE_SPELL_ID)) {
            spellXpCost = CommonConfig.HANDLER.instance().fireSpellXpCost;

            soundVolume = 1.0f;
            soundPitch = 0.66f;

            // --- spell damage logic ---
            FireSpell.fireEntitiesAround(player);

            // --- draw particles logic ---
            FireBurstManager.add(player);
        } else if (type.equals(FROSTY_SPELL_ID)) {
            spellXpCost = CommonConfig.HANDLER.instance().frostySpellXpCost;

            soundVolume = 0.93f;
            soundPitch = 0.8f;

            // --- spell damage logic ---
            FrostySpell.freezeEntitiesAround(player);

            // --- draw particles logic ---
            FrostyBurstManager.add(player);
        } else if (type.equals(NATURE_SPELL_ID)) { 
            spellXpCost = CommonConfig.HANDLER.instance().natureSpellXpCost;

            soundVolume = 0.90f;
            soundPitch = 0.93f;

            // --- spell damage logic ---
            NatureSpell.poisonEntitiesAround(player);

            // --- draw particles logic ---
            NatureBoltManager.add(player);
        }


        // --- experience descend ---
        if (!player.isCreative()) {
            boolean ancientWisdomEquipped = false;
            TrinketAttachment component = TrinketsApi.getAttachment(player);
            if (component != null) {
                ancientWisdomEquipped = component.isEquipped(ItemRegistry.ANCIENT_WISDOM);
            }
            if (!ancientWisdomEquipped) player.giveExperiencePoints(-spellXpCost);
        }

        // --- sound ---
        player.level().playSound(null,
            player.getX(), player.getY(), player.getZ(),
            SoundEvents.BLAZE_SHOOT,
            SoundSource.PLAYERS,
            soundVolume,
            soundPitch
        );
    }


    public static void tick(ServerLevel serverLevel) {
        FireBurstManager.tick(serverLevel);
        FrostyBurstManager.tick(serverLevel);
        NatureBoltManager.tick(serverLevel);
    }

}