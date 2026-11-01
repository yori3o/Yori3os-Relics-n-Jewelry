package com.yori3o.yo_relics.common.config;

import com.yori3o.yo_relics.impl.PlatformUtil;
import dev.isxander.yacl3.config.v2.api.*;
import dev.isxander.yacl3.config.v2.api.autogen.*;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.minecraft.resources.Identifier;

/** Saved server settings. Gameplay reads the immutable GameRules snapshot. */
public final class ServerConfig {
  public static final ConfigClassHandler<ServerConfig> HANDLER =
      ConfigClassHandler.createBuilder(ServerConfig.class)
          .id(Identifier.fromNamespaceAndPath("yo_relics", "server_config"))
          .serializer(
              c ->
                  GsonConfigSerializerBuilder.create(c)
                      .setPath(PlatformUtil.getConfigDir().resolve("yo_relics-server.json5"))
                      .setJson5(true)
                      .build())
          .build();

  @AutoGen(category = "server", group = "abilities")
  @IntSlider(min = 1, max = 100000, step = 1)
  @SerialEntry
  public int rageMaximum = 1200;

  @AutoGen(category = "server", group = "abilities")
  @FloatSlider(min = 0, max = 1, step = 0.01f)
  @SerialEntry
  public float rageActivationFraction = 0.99f;

  @AutoGen(category = "server", group = "abilities")
  @FloatSlider(min = 0.01f, max = 1000, step = 0.01f)
  @SerialEntry
  public float rageCostPerTick = 4.5f;

  @AutoGen(category = "server", group = "abilities")
  @IntSlider(min = 1, max = 100, step = 1)
  @SerialEntry
  public int rageSyncInterval = 10;

  @AutoGen(category = "server", group = "abilities")
  @FloatSlider(min = 0, max = 10, step = 0.01f)
  @SerialEntry
  public float rageSpeedBonus = 0.20f;

  @AutoGen(category = "server", group = "abilities")
  @FloatSlider(min = 0, max = 10, step = 0.01f)
  @SerialEntry
  public float rageDamageBonus = 0.66f;

  @AutoGen(category = "server", group = "abilities")
  @FloatSlider(min = 0, max = 100, step = 0.01f)
  @SerialEntry
  public float rageArmorBonus = 10f;

  @AutoGen(category = "server", group = "abilities")
  @FloatSlider(min = 0, max = 5, step = 0.01f)
  @SerialEntry
  public float dashStrength = 0.72f;

  @AutoGen(category = "server", group = "abilities")
  @FloatSlider(min = 0, max = 5, step = 0.01f)
  @SerialEntry
  public float aegisDashStrength = 0.9f;

  @AutoGen(category = "server", group = "abilities")
  @FloatSlider(min = 0, max = 10, step = 0.01f)
  @SerialEntry
  public float dashExhaustion = 0.66f;
}
