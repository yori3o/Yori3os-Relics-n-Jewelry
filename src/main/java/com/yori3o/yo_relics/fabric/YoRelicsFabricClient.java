package com.yori3o.yo_relics.fabric;


import com.yori3o.yo_relics.common.client.gui.*;
import com.yori3o.yo_relics.common.event.EventsHandler;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;



public class YoRelicsFabricClient implements ClientModInitializer {


	@Override
	public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("yo_relics", "dash_cooldown"),
            DashCooldownWidget::extractRenderState
        );
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("yo_relics", "void_amulet_cooldown"),
            VoidAmuletCooldownWidget::extractRenderState
        );
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("yo_relics", "rage_bar"),
            RageBarWidget::extractRenderState
        );
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("yo_relics", "spell_cooldown"),
            SpellCooldownWidget::extractRenderState
        );

        ClientPlayConnectionEvents.JOIN.register((clientPacketListener, packetSender, minecraft) -> {
            EventsHandler.clientJoin(minecraft.player);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((clientPacketListener, minecraft) -> {
            EventsHandler.clientDisconnect();
        });

        ClientTickEvents.START_LEVEL_TICK.register((clientLevel) -> {
            EventsHandler.clientWorldTick(clientLevel);
        });

        ClientTickEvents.START_CLIENT_TICK.register((mc) -> {
            EventsHandler.clientTick();
        });
	}
    
}