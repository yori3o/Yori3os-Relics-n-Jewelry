package com.yori3o.yo_relics.common.config;

import com.yori3o.yo_relics.telemetry.TelemetryOptions;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ConfigScreenFactory {

  public static Screen create(Screen parent) {
    Minecraft mc = Minecraft.getInstance();
    boolean canEditCommon = mc.getConnection() == null || mc.isLocalServer();
    List<ConfigCategory> categories = new ArrayList<>();
    if (canEditCommon) {
      categories.addAll(CommonConfig.HANDLER.generateGui().categories());
      categories.addAll(ServerConfig.HANDLER.generateGui().categories());
    }

    categories.add(TelemetryOptions.append(ClientConfig.HANDLER.generateGui().categories().getFirst()));

    return YetAnotherConfigLib.createBuilder()
        .title(Component.literal("Yori3o's Relics 'n Jewelry"))
        .categories(categories)
        .save(
            () -> {
              if (canEditCommon) {
                CommonConfig.HANDLER.save();
                ServerConfig.HANDLER.save();
              }
              ClientConfig.HANDLER.save();
              if (canEditCommon) CommonConfigSender.applyHostSettings();
            })
        .build()
        .generateScreen(parent);
  }
}
