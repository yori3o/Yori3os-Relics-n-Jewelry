package com.yori3o.yo_relics.common;


import com.yori3o.yo_relics.common.config.ClientConfig;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;



public class YoRelicsClient {

    
    public static final Category YO_RELICS_CATEGORY = new Category(Identifier.fromNamespaceAndPath("yo_relics", "abilities"));

    public static final KeyMapping DASH = new KeyMapping(
        "key.yo_relics.dash",
        InputConstants.Type.KEYSYM,
        InputConstants.UNKNOWN.getValue(),
        YO_RELICS_CATEGORY
    );

    public static final KeyMapping USE_RAGE = new KeyMapping(
        "key.yo_relics.use_rage",
        InputConstants.Type.KEYSYM,
        InputConstants.UNKNOWN.getValue(),
        YO_RELICS_CATEGORY
    );

    public static final KeyMapping SPELL = new KeyMapping(
        "key.yo_relics.spell",
        InputConstants.Type.KEYSYM,
        InputConstants.UNKNOWN.getValue(),
        YO_RELICS_CATEGORY
    );


	public static void clientInit() {

        ClientConfig.HANDLER.load();

        KeyMappingHelper.registerKeyMapping(DASH);
        KeyMappingHelper.registerKeyMapping(USE_RAGE);
        KeyMappingHelper.registerKeyMapping(SPELL);
        
	}
}