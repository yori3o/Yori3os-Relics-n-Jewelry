package com.yori3o.yo_relics.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RageUsedPayload(int requestId) implements CustomPacketPayload {
  public static final Type<RageUsedPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "rage_used"));
  public static final StreamCodec<FriendlyByteBuf, RageUsedPayload> CODEC =
      StreamCodec.of(
          (buf, value) -> {
            buf.writeVarInt(value.requestId());
          },
          buf -> new RageUsedPayload(buf.readVarInt()));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
