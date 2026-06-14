package com.yori3o.yo_relics.common.network;


import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;



public class ServerSender {

    public static void voidAmuletUse(Player player, long worldTime) {

        VoidAmuletPayload payload = new VoidAmuletPayload(
                worldTime
        );

        PlatformNetworkHelper.sendToPlayer((ServerPlayer)player, payload); // FOR 1.21.11 fabric
    }
    

    public static void sendHardModeToPlayer(Player player, boolean bool) {

        PlayerHardModePayload payload = new PlayerHardModePayload(
                bool
        );

        PlatformNetworkHelper.sendToPlayer((ServerPlayer)player, payload); // FOR 1.21.11 fabric
    }


    public static void sendCommonConfig(ServerPlayer serverPlayer, CommonConfig values) {

        Gson gson = new Gson();
        byte[] bytes = gson.toJson(values).getBytes(StandardCharsets.UTF_8);

        SendCommonConfigPayload payload = new SendCommonConfigPayload(
                bytes
        );

        PlatformNetworkHelper.sendToPlayer(serverPlayer, payload);

    }
}
