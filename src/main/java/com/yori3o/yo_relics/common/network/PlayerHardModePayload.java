package com.yori3o.yo_relics.common.network;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;



public record PlayerHardModePayload(boolean isHardMode) implements CustomPacketPayload {

    public static final Type<PlayerHardModePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "hard_mode_player"));

    public static final StreamCodec<FriendlyByteBuf, PlayerHardModePayload> CODEC =
            StreamCodec.of(
                (buf, payload) -> {
                    buf.writeBoolean(payload.isHardMode());
                },
                buf -> new PlayerHardModePayload(
                    buf.readBoolean()
                )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
