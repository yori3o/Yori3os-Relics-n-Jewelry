package com.yori3o.yo_relics.common;

import com.yori3o.yo_relics.common.config.ClientConfig;

import net.minecraft.client.KeyMapping;
//? if >=26.1 {
import net.minecraft.client.KeyMapping.Category;
//? }
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.platform.InputConstants;

import com.yori3o.yo_relics.impl.PlatformKeyMappingRegistry;

public class YoRelicsClient {

    //? if >=26.1 {
    public static final Category YO_RELICS_CATEGORY = new Category(Identifier.fromNamespaceAndPath("yo_relics", "abilities"));
    //? } else {
    /*public static final String YO_RELICS_CATEGORY = "key.category.yo_relics.abilities";
    *///? }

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

        PlatformKeyMappingRegistry.register(DASH);
        PlatformKeyMappingRegistry.register(USE_RAGE);
        PlatformKeyMappingRegistry.register(SPELL);
        
	}
}