package com.yori3o.yo_relics.common.config;

import com.yori3o.yo_relics.common.network.ServerSender;
import net.minecraft.client.Minecraft;

/** Client-only host configuration action. Dedicated servers never expose a live reload path. */
public final class CommonConfigSender {
  private CommonConfigSender() {}

  public static void applyHostSettings() {
    var server = Minecraft.getInstance().getSingleplayerServer();
    if (server == null) {
      GameRules.resetClient();
      return;
    }
    server.execute(
        () -> {
          GameRules.updateFromConfig();
          for (var player : server.getPlayerList().getPlayers()) {
            com.yori3o.yo_relics.common.accessory.ManagedRelicModifiers.rebuild(player);
            com.yori3o.yo_relics.impl.EquipmentPlatform.refreshSlotModifiers(player);
            ServerSender.sendCommonConfig(player, GameRules.server());
          }
        });
  }
}
