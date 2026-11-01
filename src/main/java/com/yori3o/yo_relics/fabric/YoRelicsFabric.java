//? if fabric {
package com.yori3o.yo_relics.fabric;

import com.yori3o.yo_relics.common.YoRelics;
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.event.EventsHandler;
import com.yori3o.yo_relics.common.network.ClientPacketReceiver;
import com.yori3o.yo_relics.common.network.ServerPacketReceiver;
import com.yori3o.yo_relics.common.network.ServerSender;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class YoRelicsFabric implements ModInitializer {

	@Override
	public void onInitialize() {
        (new YoRelics()).init();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(server -> com.yori3o.yo_relics.common.config.GameRules.updateFromConfig());
        com.yori3o.yo_relics.impl.EquipmentPlatform.register();

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> com.yori3o.yo_relics.common.server.AbilityState.forget(handler.player));
        ServerPacketReceiver.registerPackets();
        ClientPacketReceiver.registerPackets();

        ServerPlayerEvents.JOIN.register((player) -> {
            EventsHandler.onPlayerJoin(player);
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            return EventsHandler.canAppliedDamage(entity, source);
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, amount, affected, hurt) -> {
            if (affected > 0) EventsHandler.onAppliedDamage(entity, source);
        });

        ServerTickEvents.START_SERVER_TICK.register((server) -> {
            EventsHandler.serverStartTick(server);
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            EventsHandler.afterRespawn(oldPlayer, newPlayer, alive);
        });

	    ServerPlayConnectionEvents.JOIN.register((serverGamePacketListenerImpl, packetSender, minecraftServer) -> {
            ServerPlayerJoin(serverGamePacketListenerImpl.player);
        });
    }

    public static final void ServerPlayerJoin(Player serverPlayer) {
        ServerSender.sendCommonConfig((ServerPlayer)serverPlayer, com.yori3o.yo_relics.common.config.GameRules.server());
    }
    
}
//? }
