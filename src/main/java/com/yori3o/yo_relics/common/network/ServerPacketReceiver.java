package com.yori3o.yo_relics.common.network;


import com.yori3o.yo_relics.common.sound.SoundRegistry;
import com.yori3o.yo_relics.common.server.RageServerHandler;
import com.yori3o.yo_relics.common.server.SpellHandler;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;



public class ServerPacketReceiver {


    public static void registerPackets() {
        PlatformNetworkHelper.registerC2S(
            DashPayload.TYPE,
            DashPayload.CODEC,
            (payload, context) -> {
                ServerPlayer player = (ServerPlayer)context.getPlayer();
            
                context.enqueue(() -> {
                    player.causeFoodExhaustion(0.66f);

                    player.level().playSound(null,
                            player.getX(), player.getY(), player.getZ(),
                            SoundRegistry.DASH,
                            SoundSource.PLAYERS,
                            0.66f,
                            1.0f
                    );
                });
            }
        );

        PlatformNetworkHelper.registerC2S(
            RageUsedPayload.TYPE,
            RageUsedPayload.CODEC,
            (payload, context) -> {

                ServerPlayer player = (ServerPlayer)context.getPlayer();

                int duration = payload.duration();
                
                context.enqueue(() -> {
                    RageServerHandler.ragesLeft.put(player.getUUID(), duration);
                    RageServerHandler.activeRageForPlayer(player);
                });
            }
        );

        PlatformNetworkHelper.registerC2S(
            CastSpellPayload.TYPE,
            CastSpellPayload.CODEC,
            (payload, context) -> {

                ServerPlayer player = (ServerPlayer)context.getPlayer();
                
                String type = payload.spellType();

                context.enqueue(() -> {

                    SpellHandler.spellCast(type, player);

                });
            }
        );
    }
}
