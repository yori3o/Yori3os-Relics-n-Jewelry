package com.yori3o.yo_relics.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DashPayload(int requestId, float forward, float strafe)
    implements CustomPacketPayload {
  public static final Type<DashPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "dash"));
  public static final StreamCodec<FriendlyByteBuf, DashPayload> CODEC =
      StreamCodec.of(
          (buf, value) -> {
            buf.writeVarInt(value.requestId());
            buf.writeFloat(value.forward());
            buf.writeFloat(value.strafe());
          },
          buf -> new DashPayload(buf.readVarInt(), buf.readFloat(), buf.readFloat()));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
