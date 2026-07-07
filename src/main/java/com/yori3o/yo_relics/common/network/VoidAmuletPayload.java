package com.yori3o.yo_relics.common.network;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;



public record VoidAmuletPayload(long lastUse) implements CustomPacketPayload {

    public static final Type<VoidAmuletPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "void_amulet_used"));

    public static final StreamCodec<FriendlyByteBuf, VoidAmuletPayload> CODEC =
            StreamCodec.of(
                (buf, payload) -> {
                    buf.writeLong(payload.lastUse());
                },
                buf -> new VoidAmuletPayload(
                    buf.readLong()
                )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
