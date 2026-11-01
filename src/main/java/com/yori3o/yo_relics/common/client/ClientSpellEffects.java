package com.yori3o.yo_relics.common.client;
import com.yori3o.yo_relics.common.config.ClientConfig;
import com.yori3o.yo_relics.common.network.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import java.util.ArrayDeque;

public final class ClientSpellEffects {
 private static final ArrayDeque<Effect> EFFECTS = new ArrayDeque<>();
 private static ClientLevel boundLevel;
 private abstract static class Effect {
  final RandomSource particles; int age;
  Effect(long seed) { particles = RandomSource.create(seed ^ 0x5DEECE66DL); }
  abstract void emit(ClientLevel level, SpellVisuals.Emitter emitter);
  abstract int duration();
 }
 private static final class Cast extends Effect {
  final SpellEffectPayload event; final double[] ground;
  Cast(SpellEffectPayload event, ClientLevel level) {
   super(event.seed()); this.event = event;
   ground = event.spell() == com.yori3o.yo_relics.common.spell.SpellId.FROSTY ? new double[SpellVisuals.FROST_SPIKES] : null;
   if (ground != null) for (int i = 0; i < ground.length; i++) ground[i] = groundHeight(level, SpellVisuals.frostSpikeBase(event.origin(), event.seed(), i));
  }
  @Override void emit(ClientLevel level, SpellVisuals.Emitter out) { SpellVisuals.emit(event.spell(),event.origin(),event.direction(),age,event.seed(),ground,out); }
  @Override int duration() { return SpellVisuals.duration(event.spell()); }
 }
 private static final class Hit extends Effect {
  final SpellHitPayload event;
  Hit(SpellHitPayload event) { super(event.seed()); this.event = event; }
  @Override void emit(ClientLevel level, SpellVisuals.Emitter out) {
   var entity = level.getEntity(event.entityId());
   var position = entity == null || entity.isRemoved() ? event.position() : entity.position();
   SpellVisuals.hit(event.spell(),position,event.width(),event.height(),age,event.seed(),out);
  }
  @Override int duration() { return SpellVisuals.HIT_DURATION; }
 }
 private ClientSpellEffects() {}
 private static boolean sameDimension(ClientLevel level, Identifier dimension) {
  //? if >=26.1 {
  return level.dimension().identifier().equals(dimension);
  //? } else {
  /*return level.dimension().location().equals(dimension);
  *///? }
 }
 public static void receive(SpellEffectPayload event) {
  var level = Minecraft.getInstance().level;
  if (level != null && sameDimension(level,event.dimension())) { add(level, new Cast(event,level)); ClientSpellLights.cast(level,event); }
 }
 public static void receiveHit(SpellHitPayload event) {
  var level = Minecraft.getInstance().level;
  if (level != null && sameDimension(level,event.dimension())) { add(level, new Hit(event)); ClientSpellLights.hit(level,event); }
 }
 private static void add(ClientLevel level, Effect effect) {
  if (boundLevel != level) { EFFECTS.clear(); boundLevel = level; }
  int maximum = Math.clamp(ClientConfig.HANDLER.instance().maxSpellEffects,1,512);
  while (EFFECTS.size() >= maximum) EFFECTS.removeFirst();
  EFFECTS.addLast(effect); emit(level,effect);
 }
 public static void tick(ClientLevel level) {
  if (boundLevel != level) { EFFECTS.clear(); boundLevel = level; }
  for (var it = EFFECTS.iterator(); it.hasNext();) {
   var effect = it.next(); effect.age++;
   if (effect.age >= effect.duration()) it.remove(); else emit(level,effect);
  }
 }
 private static void emit(ClientLevel level, Effect effect) {
  var mc = Minecraft.getInstance();
  float configured = ClientConfig.HANDLER.instance().spellParticleDensity;
  float density = Float.isFinite(configured) ? Math.clamp(configured,0,1) : 1;
  density *= switch(mc.options.particles().get()) { case MINIMAL -> 0f; case DECREASED -> .5f; default -> 1f; };
  if (density == 0) return;
  final float chance = density;
  effect.emit(level,(type,position,lifetime,anchored) -> {
   if (mc.player == null || mc.player.distanceToSqr(position) > 32*32 || effect.particles.nextFloat() >= chance) return;
   double spread = anchored ? .004 : .014;
   double x = position.x + effect.particles.nextGaussian()*spread;
   double z = position.z + effect.particles.nextGaussian()*spread;
   double y = position.y + (anchored ? 0 : effect.particles.nextGaussian()*.014);
   var particle = mc.particleEngine.createParticle(type,x,y,z,0,0,0);
   if (particle != null) {
    if (lifetime != SpellVisuals.NATURAL_LIFETIME) particle.setLifetime(lifetime);
    if (type == net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER) particle.scale(SpellVisuals.HAPPY_PARTICLE_SCALE);
    if (anchored) {
     ((com.yori3o.yo_relics.common.mixin.SpellParticleAccess)(Object)particle).yo_relics$setGravity(0);
     particle.setParticleSpeed(0,0,0);
    } else if (type != net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR) particle.setParticleSpeed(effect.particles.nextGaussian()*.0038,effect.particles.nextGaussian()*.0038,effect.particles.nextGaussian()*.0038);
   }
  });
 }
 private static double groundHeight(ClientLevel level, net.minecraft.world.phys.Vec3 point) {
  int top = (int)Math.floor(point.y) + 2;
  double closest = Double.NaN, distance = Double.POSITIVE_INFINITY;
  for (int y = top; y >= top - 5; y--) {
   var pos = BlockPos.containing(point.x,y,point.z);
   if (!level.hasChunkAt(pos)) return Double.NaN;
   var shape = level.getBlockState(pos).getCollisionShape(level,pos);
   if (!shape.isEmpty()) {
    double height = y + shape.max(Direction.Axis.Y);
    if (Math.abs(height-point.y) < distance) { closest = height; distance = Math.abs(height-point.y); }
   }
  }
  return closest;
 }
 public static void clear() { EFFECTS.clear(); boundLevel = null; ClientSpellLights.clear(); }
}
