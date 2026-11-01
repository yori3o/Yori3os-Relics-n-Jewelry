package com.yori3o.yo_relics.common.network;

import net.minecraft.network.FriendlyByteBuf;

/** Only remaining ticks cross the network; deadlines live solely in server RAM. */
public record AbilitySnapshot(
    int processedRequest,
    boolean rageAvailable,
    int dashRemaining,
    int dashDuration,
    int spellRemaining,
    int spellDuration,
    float rage,
    boolean usingRage) {
  public void write(FriendlyByteBuf buf) {
    buf.writeVarInt(processedRequest);
    buf.writeBoolean(rageAvailable);
    buf.writeVarInt(dashRemaining);
    buf.writeVarInt(dashDuration);
    buf.writeVarInt(spellRemaining);
    buf.writeVarInt(spellDuration);
    buf.writeFloat(rage);
    buf.writeBoolean(usingRage);
  }

  public static AbilitySnapshot read(FriendlyByteBuf buf) {
    return new AbilitySnapshot(
        buf.readVarInt(),
        buf.readBoolean(),
        buf.readVarInt(),
        buf.readVarInt(),
        buf.readVarInt(),
        buf.readVarInt(),
        buf.readFloat(),
        buf.readBoolean());
  }
}
