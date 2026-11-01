package com.yori3o.yo_relics.common.config;

import com.yori3o.yo_relics.impl.PlatformUtil;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.autogen.AutoGen;
import dev.isxander.yacl3.config.v2.api.autogen.Boolean;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.minecraft.resources.Identifier;

public class ClientConfig {

  public static ConfigClassHandler<ClientConfig> HANDLER =
      ConfigClassHandler.createBuilder(ClientConfig.class)
          .id(
              Identifier.fromNamespaceAndPath(
                  com.yori3o.yo_relics.common.YoRelics.MOD_ID, "client_config"))
          .serializer(
              config ->
                  GsonConfigSerializerBuilder.create(config)
                      .setPath(PlatformUtil.getConfigDir().resolve("yo_relics-client.json5"))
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

  @AutoGen(group = "spell_menu", category = "client")
  @dev.isxander.yacl3.config.v2.api.autogen.IntSlider(min = 12, max = 160, step = 1)
  @SerialEntry
  public int spellMenuOffsetY = 36;

  @AutoGen(group = "spell_menu", category = "client")
  @Boolean
  @SerialEntry
  public boolean rememberSpellSelection = true;

  @AutoGen(group = "spell_menu", category = "client")
  @Boolean
  @SerialEntry
  public boolean invertSpellScroll = false;

  @AutoGen(group = "effects", category = "client")
  @dev.isxander.yacl3.config.v2.api.autogen.FloatSlider(min = 0, max = 1, step = 0.05f)
  @SerialEntry
  public float spellParticleDensity = 1f;

  @AutoGen(group = "effects", category = "client")
  @dev.isxander.yacl3.config.v2.api.autogen.IntSlider(min = 1, max = 512, step = 1)
  @SerialEntry
  public int maxSpellEffects = 128;

  @AutoGen(group = "effects", category = "client")
  @Boolean
  @SerialEntry
  public boolean spellLighting = true;

  @AutoGen(group = "effects", category = "client")
  @dev.isxander.yacl3.config.v2.api.autogen.FloatSlider(min = 0, max = 1, step = 0.05f)
  @SerialEntry
  public float spellLightStrength = 1f;
}
