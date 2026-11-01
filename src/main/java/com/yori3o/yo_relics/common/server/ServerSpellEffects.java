package com.yori3o.yo_relics.common.server;
import com.yori3o.yo_relics.common.network.SpellEffectPayload;
import com.yori3o.yo_relics.common.spell.SpellId;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;
import net.minecraft.server.level.*;
public final class ServerSpellEffects {
 private ServerSpellEffects() {}
 public static void send(ServerPlayer caster, SpellId spell) {
  var level = (ServerLevel)caster.level();
  //? if >=26.1 {
  var dimension = level.dimension().identifier();
  //? } else {
  /*var dimension = level.dimension().location();
  *///? }
  var payload = new SpellEffectPayload(dimension, spell, caster.position(), caster.getLookAngle(), level.getRandom().nextLong());
  for (var player : level.players()) if (player.distanceToSqr(caster) <= 64 * 64) PlatformNetworkHelper.sendToPlayer(player, payload);
 }
 public static void hit(net.minecraft.world.entity.LivingEntity target, SpellId spell) {
  var level = (ServerLevel)target.level();
  //? if >=26.1 {
  var dimension = level.dimension().identifier();
  //? } else {
  /*var dimension = level.dimension().location();
  *///? }
  var payload = new com.yori3o.yo_relics.common.network.SpellHitPayload(dimension,spell,target.getId(),target.position(),target.getBbWidth(),target.getBbHeight(),level.getRandom().nextLong());
  for (var player : level.players()) if (player.distanceToSqr(target) <= 64*64) PlatformNetworkHelper.sendToPlayer(player,payload);
 }
}
