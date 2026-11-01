package com.yori3o.yo_relics.common.network;

import com.yori3o.yo_relics.common.spell.SpellId;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** One confirmed visual event replaces hundreds of individual server particle packets. */
public record SpellEffectPayload(
    Identifier dimension, SpellId spell, Vec3 origin, Vec3 direction, long seed)
    implements CustomPacketPayload {
  public static final Type<SpellEffectPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "spell_effect"));
  public static final StreamCodec<FriendlyByteBuf, SpellEffectPayload> CODEC =
      StreamCodec.of(
          (buf, value) -> {
            buf.writeUtf(value.dimension().toString(), 256);
            buf.writeEnum(value.spell());
            writeVector(buf, value.origin());
            writeVector(buf, value.direction());
            buf.writeLong(value.seed());
          },
          buf ->
              new SpellEffectPayload(
                  Identifier.parse(buf.readUtf(256)),
                  buf.readEnum(SpellId.class),
                  readVector(buf),
                  readVector(buf),
                  buf.readLong()));

  private static void writeVector(FriendlyByteBuf buf, Vec3 vector) {
    buf.writeDouble(vector.x);
    buf.writeDouble(vector.y);
    buf.writeDouble(vector.z);
  }

  private static Vec3 readVector(FriendlyByteBuf buf) {
    return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
