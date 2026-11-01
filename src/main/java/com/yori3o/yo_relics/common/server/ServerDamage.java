package com.yori3o.yo_relics.common.server;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
/** Version-specific damage API, shared by every spell. */
public final class ServerDamage {
 private ServerDamage() {}
 public static boolean spell(LivingEntity target, DamageSource source, float damage, com.yori3o.yo_relics.common.spell.SpellId spell) {
  float health = target.getHealth(), absorption = target.getAbsorptionAmount();
  boolean accepted = hurt(target,source,damage);
  if (accepted && (target.getHealth() < health || target.getAbsorptionAmount() < absorption)) ServerSpellEffects.hit(target,spell);
  return accepted;
 }
 public static boolean hurt(LivingEntity target, DamageSource source, float damage) {
  if (!(target.level() instanceof ServerLevel level)) return false;
  //? if >=26.1 {
  return target.hurtServer(level, source, damage);
  //? } else {
  /*return target.hurt(source, damage);
  *///? }
 }
}
