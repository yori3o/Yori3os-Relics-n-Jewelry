package com.yori3o.yo_relics.common.network;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;



public record DashPayload() implements CustomPacketPayload {

    public static final Type<DashPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "play_dash_sound"));

    public static final StreamCodec<FriendlyByteBuf, DashPayload> CODEC =
            StreamCodec.of(
                (buf, payload) -> {       
                },
                buf -> new DashPayload(
                )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
