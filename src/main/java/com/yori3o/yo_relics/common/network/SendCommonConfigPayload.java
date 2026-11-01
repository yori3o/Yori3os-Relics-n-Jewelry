package com.yori3o.yo_relics.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SendCommonConfigPayload(com.yori3o.yo_relics.common.config.GameRules.Snapshot rules)
    implements CustomPacketPayload {
  public static final Type<SendCommonConfigPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "send_common_config"));
  public static final StreamCodec<FriendlyByteBuf, SendCommonConfigPayload> CODEC =
      StreamCodec.of(
          (buf, value) -> {
            value.rules().write(buf);
          },
          buf ->
              new SendCommonConfigPayload(
                  com.yori3o.yo_relics.common.config.GameRules.Snapshot.read(buf)));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
