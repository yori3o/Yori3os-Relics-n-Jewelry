package com.yori3o.yo_relics.common.network;

import com.yori3o.yo_relics.common.client.*;
import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.event.ClientEvents;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;

public final class ClientPacketReceiver {
  private ClientPacketReceiver() {}

  public static void registerPackets() {
    PlatformNetworkHelper.registerS2C(
        SpellHitPayload.TYPE,
        SpellHitPayload.CODEC,
        (payload, context) -> context.enqueue(() -> ClientSpellEffects.receiveHit(payload)));
    PlatformNetworkHelper.registerS2C(
        SpellEffectPayload.TYPE,
        SpellEffectPayload.CODEC,
        (payload, context) -> context.enqueue(() -> ClientSpellEffects.receive(payload)));
    PlatformNetworkHelper.registerS2C(
        ActionResultPayload.TYPE,
        ActionResultPayload.CODEC,
        (payload, context) -> context.enqueue(() -> ClientPredictions.result(payload)));
    PlatformNetworkHelper.registerS2C(
        AbilityStatePayload.TYPE,
        AbilityStatePayload.CODEC,
        (payload, context) ->
            context.enqueue(() -> ClientPredictions.state(payload.state(), payload.reset())));
    PlatformNetworkHelper.registerS2C(
        VoidAmuletPayload.TYPE,
        VoidAmuletPayload.CODEC,
        (payload, context) ->
            context.enqueue(
                () -> {
                  CooldownHandler.voidAmuletLastUse = payload.lastUse();
                  WidgetsHandler.setActiveVoidWidget(true);
                }));
    PlatformNetworkHelper.registerS2C(
        PlayerHardModePayload.TYPE,
        PlayerHardModePayload.CODEC,
        (payload, context) ->
            context.enqueue(() -> ClientEvents.setHardMode(payload.isHardMode())));
    PlatformNetworkHelper.registerS2C(
        SendCommonConfigPayload.TYPE,
        SendCommonConfigPayload.CODEC,
        (payload, context) -> context.enqueue(() -> GameRules.acceptServerRules(payload.rules())));
  }
}
