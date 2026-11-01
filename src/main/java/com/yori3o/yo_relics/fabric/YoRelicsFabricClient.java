//? if fabric {
package com.yori3o.yo_relics.fabric;

import com.yori3o.yo_relics.common.client.gui.*;
import com.yori3o.yo_relics.common.event.ClientEvents;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//? } else {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///? }

public class YoRelicsFabricClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
        com.yori3o.yo_relics.common.YoRelicsClient.clientInit();
        //? if >=26.1 {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("yo_relics", "spell_menu"), SpellMenuWidget::extractRenderState);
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

        //? } else {
        /*HudRenderCallback.EVENT.register((graphics, delta) -> {
            DashCooldownWidget.extractRenderState(graphics, delta);
            VoidAmuletCooldownWidget.extractRenderState(graphics, delta);
            RageBarWidget.extractRenderState(graphics, delta);
            SpellCooldownWidget.extractRenderState(graphics, delta);
            SpellMenuWidget.extractRenderState(graphics, delta);
        });
        *///? }


        ClientPlayConnectionEvents.DISCONNECT.register((clientPacketListener, minecraft) -> {
            ClientEvents.clearRageData();
        });

        ClientTickEvents.START_LEVEL_TICK.register((clientLevel) -> {
            ClientEvents.rageTick(clientLevel);
        });

        ClientTickEvents.START_CLIENT_TICK.register((mc) -> {
            ClientEvents.clientTick();
        });
	}
    
}
//? }
