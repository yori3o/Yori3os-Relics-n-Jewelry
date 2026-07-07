package com.yori3o.yo_relics.common.network;


import com.yori3o.yo_relics.common.client.CooldownHandler;
import com.yori3o.yo_relics.common.client.RageHandler;
import com.yori3o.yo_relics.common.client.WidgetsHandler;
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.event.Events;
import com.yori3o.yo_relics.common.sound.SoundRegistry;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;

import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;



public class ClientPacketReceiver {


    public static void registerPackets() {
        PlatformNetworkHelper.registerS2C(
            VoidAmuletPayload.TYPE,
            VoidAmuletPayload.CODEC,
            (payload, context) -> {
                CooldownHandler.voidAmuletLastUse = payload.lastUse();
                WidgetsHandler.setActiveVoidWidget(true);
            }
        );
        PlatformNetworkHelper.registerS2C(
            PlayerHardModePayload.TYPE,
            PlayerHardModePayload.CODEC,
            (payload, context) -> {
                boolean bool = payload.isHardMode();
                if (bool && !Minecraft.getInstance().player.isCreative() && !RageHandler.rageActive) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundRegistry.CRIMSON_COVENANT_RING_EQUIPPED, 1.0f, 0.55f));
                }
                RageHandler.rageActive = bool;
                WidgetsHandler.setActiveRageWidget(bool);
            }
        );
        PlatformNetworkHelper.registerS2C(
            SendCommonConfigPayload.TYPE,
            SendCommonConfigPayload.CODEC,
            (payload, context) -> {

                byte[] bytes = payload.values();
                String json = new String(bytes, StandardCharsets.UTF_8);
                Gson gson = new Gson();
                CommonConfig values = gson.fromJson(json, CommonConfig.class);

                CommonConfig.copyConfig(values, CommonConfig.HANDLER.instance());

                Events.updateSpellbooksAttributes();
            }
        );
    }
}
