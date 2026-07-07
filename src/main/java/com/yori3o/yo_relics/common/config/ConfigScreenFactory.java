package com.yori3o.yo_relics.common.config;


import com.yori3o.yo_relics.common.event.Events;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.YetAnotherConfigLib;

import java.util.ArrayList;
import java.util.List;



public final class ConfigScreenFactory {

    public static Screen create(Screen parent) {
        List<ConfigCategory> categories = new ArrayList<>(
                CommonConfig.HANDLER.generateGui().categories()
        );

        categories.add(
                ClientConfig.HANDLER.generateGui().categories().getFirst()
        );

        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Yori3o's Relics 'n Jewelry"))
                .categories(categories)
                .save(() -> {
                    CommonConfig.HANDLER.save();
                    ClientConfig.HANDLER.save();
                    if (Minecraft.getInstance().isLocalServer()) {
                        Events.updateSpellbooksAttributes();
                        CommonConfig.sendCommonConfigToAllPlayersInMultiplayer();
                    }
                })
                .build()
                .generateScreen(parent);
            }

}
