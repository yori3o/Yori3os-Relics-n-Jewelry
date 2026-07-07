package com.yori3o.yo_relics.common.config;


import net.minecraft.resources.Identifier;

import net.fabricmc.loader.api.FabricLoader;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.autogen.AutoGen;
import dev.isxander.yacl3.config.v2.api.autogen.Boolean;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;



public class ClientConfig {

    public static ConfigClassHandler<ClientConfig> HANDLER = ConfigClassHandler.createBuilder(ClientConfig.class)
            .id(Identifier.fromNamespaceAndPath(com.yori3o.yo_relics.common.YoRelics.MOD_ID, "client_config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("yo_relics-client.json5"))
                    .setJson5(true)
                    .build())
            .build();
    
    @AutoGen(group = "gui", category = "client")
    @Boolean
    @SerialEntry
    public boolean cooldownBarsEnabled = true;

    @AutoGen(group = "gui", category = "client")
    @Boolean
    @SerialEntry
    public boolean timeLeftOnCooldownBars = true;

}