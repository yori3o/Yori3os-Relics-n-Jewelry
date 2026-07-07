package com.yori3o.yo_relics.common.network;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;



public record RageUsedPayload(int duration) implements CustomPacketPayload {

    public static final Type<RageUsedPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "rage_used"));

    public static final StreamCodec<FriendlyByteBuf, RageUsedPayload> CODEC =
            StreamCodec.of(
                (buf, payload) -> {
                    buf.writeInt(payload.duration());
                },
                buf -> new RageUsedPayload(
                buf.readInt()
                )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
