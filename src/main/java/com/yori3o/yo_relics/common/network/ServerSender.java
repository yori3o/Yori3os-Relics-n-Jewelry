package com.yori3o.yo_relics.common.network;

import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class ServerSender {
  private ServerSender() {}

  public static void voidAmuletUse(Player player, long time) {
    PlatformNetworkHelper.sendToPlayer((ServerPlayer) player, new VoidAmuletPayload(time));
  }

  public static void sendHardModeToPlayer(Player player, boolean enabled) {
    PlatformNetworkHelper.sendToPlayer((ServerPlayer) player, new PlayerHardModePayload(enabled));
  }

  public static void sendCommonConfig(ServerPlayer player, GameRules.Snapshot rules) {
    PlatformNetworkHelper.sendToPlayer(player, new SendCommonConfigPayload(rules));
  }
}
