package com.yori3o.yo_relics.common.network;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;



public record CastSpellPayload(String spellType) implements CustomPacketPayload {

    public static final Type<CastSpellPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "spell"));

    public static final StreamCodec<FriendlyByteBuf, CastSpellPayload> CODEC =
            StreamCodec.of(
                (buf, payload) -> {
                    buf.writeUtf(payload.spellType());
                },
                buf -> new CastSpellPayload(
                    buf.readUtf()
                )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
