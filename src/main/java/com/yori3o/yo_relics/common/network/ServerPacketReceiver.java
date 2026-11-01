package com.yori3o.yo_relics.common.network;

import com.yori3o.yo_relics.common.server.AbilityActions;
import com.yori3o.yo_relics.common.server.AbilityState;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;

public final class ServerPacketReceiver {
  private ServerPacketReceiver() {}

  public static void registerPackets() {
    PlatformNetworkHelper.registerC2S(
        DashPayload.TYPE,
        DashPayload.CODEC,
        (payload, context) ->
            context.enqueue(
                () -> {
                  var player = (ServerPlayer) context.getPlayer();
                  reply(
                      player,
                      payload.requestId(),
                      AbilityKind.DASH,
                      AbilityActions.dash(
                          player, payload.requestId(), payload.forward(), payload.strafe()));
                }));
    PlatformNetworkHelper.registerC2S(
        RageUsedPayload.TYPE,
        RageUsedPayload.CODEC,
        (payload, context) ->
            context.enqueue(
                () -> {
                  var player = (ServerPlayer) context.getPlayer();
                  reply(
                      player,
                      payload.requestId(),
                      AbilityKind.RAGE,
                      AbilityActions.rage(player, payload.requestId()));
                }));
    PlatformNetworkHelper.registerC2S(
        CastSpellPayload.TYPE,
        CastSpellPayload.CODEC,
        (payload, context) ->
            context.enqueue(
                () -> {
                  var player = (ServerPlayer) context.getPlayer();
                  reply(
                      player,
                      payload.requestId(),
                      AbilityKind.SPELL,
                      AbilityActions.cast(player, payload.requestId(), payload.spell()));
                }));
  }

  private static void reply(
      ServerPlayer player, int id, AbilityKind ability, ActionOutcome outcome) {
    // A vanilla teleport rejects queued predicted movement until the client acknowledges it.
    if (ability == AbilityKind.DASH
        && outcome != ActionOutcome.ACCEPTED
        && player.isAlive()
        && !player.isRemoved()) {
      player.connection.teleport(
          player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
      player.connection.send(new ClientboundSetEntityMotionPacket(player));
    }
    PlatformNetworkHelper.sendToPlayer(
        player, new ActionResultPayload(id, ability, outcome, AbilityState.snapshot(player)));
  }
}
