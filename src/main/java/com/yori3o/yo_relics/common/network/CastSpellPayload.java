package com.yori3o.yo_relics.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CastSpellPayload(int requestId, com.yori3o.yo_relics.common.spell.SpellId spell)
    implements CustomPacketPayload {
  public static final Type<CastSpellPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "spell"));
  public static final StreamCodec<FriendlyByteBuf, CastSpellPayload> CODEC =
      StreamCodec.of(
          (buf, value) -> {
            buf.writeVarInt(value.requestId());
            buf.writeEnum(value.spell());
          },
          buf ->
              new CastSpellPayload(
                  buf.readVarInt(), buf.readEnum(com.yori3o.yo_relics.common.spell.SpellId.class)));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
