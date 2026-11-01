package com.yori3o.yo_relics.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ActionResultPayload(
    int requestId, AbilityKind ability, ActionOutcome outcome, AbilitySnapshot state)
    implements CustomPacketPayload {
  public static final Type<ActionResultPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "action_result"));
  public static final StreamCodec<FriendlyByteBuf, ActionResultPayload> CODEC =
      StreamCodec.of(
          (buf, value) -> {
            buf.writeVarInt(value.requestId());
            buf.writeEnum(value.ability());
            buf.writeEnum(value.outcome());
            value.state().write(buf);
          },
          buf ->
              new ActionResultPayload(
                  buf.readVarInt(),
                  buf.readEnum(AbilityKind.class),
                  buf.readEnum(ActionOutcome.class),
                  AbilitySnapshot.read(buf)));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
