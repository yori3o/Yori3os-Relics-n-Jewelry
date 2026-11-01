package com.yori3o.yo_relics.common.network;

import com.yori3o.yo_relics.common.spell.SpellId;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Sent only for actual health/absorption loss, with a fallback position for killed/untracked
 * targets.
 */
public record SpellHitPayload(
    Identifier dimension,
    SpellId spell,
    int entityId,
    Vec3 position,
    float width,
    float height,
    long seed)
    implements CustomPacketPayload {
  public static final Type<SpellHitPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("yo_relics", "spell_hit"));
  public static final StreamCodec<FriendlyByteBuf, SpellHitPayload> CODEC =
      StreamCodec.of(
          (buf, p) -> {
            buf.writeUtf(p.dimension().toString(), 256);
            buf.writeEnum(p.spell());
            buf.writeVarInt(p.entityId());
            buf.writeDouble(p.position().x);
            buf.writeDouble(p.position().y);
            buf.writeDouble(p.position().z);
            buf.writeFloat(p.width());
            buf.writeFloat(p.height());
            buf.writeLong(p.seed());
          },
          buf ->
              new SpellHitPayload(
                  Identifier.parse(buf.readUtf(256)),
                  buf.readEnum(SpellId.class),
                  buf.readVarInt(),
                  new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
                  buf.readFloat(),
                  buf.readFloat(),
                  buf.readLong()));

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
