package com.yori3o.yo_relics.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AbilityStatePayload(AbilitySnapshot state, boolean reset)
    implements CustomPacketPayload {
  public static final Type<AbilityStatePayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "ability_state"));
  public static final StreamCodec<FriendlyByteBuf, AbilityStatePayload> CODEC =
      StreamCodec.of(
          (buf, value) -> {
            value.state().write(buf);
            buf.writeBoolean(value.reset());
          },
          buf -> new AbilityStatePayload(AbilitySnapshot.read(buf), buf.readBoolean()));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
