package com.yori3o.yo_relics.common.client;

import com.yori3o.yo_relics.common.spell.SpellId;
import net.minecraft.core.particles.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Readable spell shapes with gentle drift; icicles remain anchored after growing. */
public final class SpellVisuals {
  public static final int FROST_SPIKES = 7;
  public static final int HIT_DURATION = 3;
  public static final int NATURAL_LIFETIME = -1;
  public static final float HAPPY_PARTICLE_SCALE = .85f;

  @FunctionalInterface
  public interface Emitter {
    void emit(ParticleOptions type, Vec3 position, int lifetime, boolean anchored);

    default void emit(ParticleOptions type, Vec3 position, int lifetime) {
      emit(type, position, lifetime, false);
    }
  }

  private SpellVisuals() {}

  public static int duration(SpellId spell) {
    return 8;
  }

  public static ParticleOptions particle(SpellId spell) {
    return switch (spell) {
      case FIRE -> ParticleTypes.FLAME;
      case FROSTY -> ParticleTypes.SOUL_FIRE_FLAME;
      case NATURE -> ParticleTypes.HAPPY_VILLAGER;
    };
  }

  public static Vec3 frostSpikeBase(Vec3 origin, long seed, int index) {
    var random = RandomSource.create(seed ^ (0x9E3779B97F4A7C15L * (index + 1)));
    double angle = (index + random.nextDouble() * .6) * Math.PI * 2 / FROST_SPIKES;
    double radius = 1.0 + random.nextDouble() * 3.3;
    return origin.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
  }

  public static void emit(
      SpellId spell,
      Vec3 origin,
      Vec3 direction,
      int age,
      long seed,
      double[] ground,
      Emitter emitter) {
    if (age < 0 || age >= duration(spell)) return;
    var random = RandomSource.create(seed + age);
    if (spell == SpellId.NATURE) {
      if (age % 3 == 0)
        ring(origin.add(0, .1, 0), .6 + age * .06, 24, particle(spell), 28, emitter);
      nature(origin, direction, age, random, emitter);
      return;
    }
    if (age == 0) {
      for (int i = 0; i < (spell == SpellId.FIRE ? 8 : 10); i++)
        emitter.emit(
            particle(spell),
            origin.add(
                (random.nextDouble() - .5) * .4,
                .15 + random.nextDouble() * .4,
                (random.nextDouble() - .5) * .4),
            24);
    }
    int layer = age + 1;
    ring(origin.add(0, .1, 0), layer * (4.65 / 8), 24 + layer * 6, particle(spell), 24, emitter);
    if (spell == SpellId.FROSTY && ground != null && ground.length == FROST_SPIKES) {
      for (int i = 0; i < FROST_SPIKES; i++) {
        int growth = age - i % 3;
        if (growth < 0 || growth >= 6 || !Double.isFinite(ground[i])) continue;
        Vec3 base = frostSpikeBase(origin, seed, i);
        double step = (.9 + (i % 3) * .2) / 6;
        {
          double y = ground[i] + .04 + (growth + 1) * step;
          emitter.emit(ParticleTypes.SNOWFLAKE, new Vec3(base.x, y, base.z), 24, true);
        }
      }
    }
  }

  private static void nature(
      Vec3 origin, Vec3 direction, int age, RandomSource random, Emitter emitter) {
    if (age % 2 != 0) return;
    int section = age / 2;
    Vec3 dir = direction.normalize();
    Vec3 right =
        dir.cross(Math.abs(dir.y) > .999 ? new Vec3(0, 0, 1) : new Vec3(0, 1, 0)).normalize();
    Vec3 up = right.cross(dir).normalize(), start = origin.add(0, 1.1, 0);
    for (int i = 0; i < 24; i++) {
      double distance = (section + i / 24.0) * 2.5;
      Vec3 point =
          start
              .add(dir.scale(distance))
              .add(right.scale(Math.sin(distance * 2) * .18))
              .add(up.scale((random.nextDouble() - .5) * .12));
      emitter.emit(ParticleTypes.HAPPY_VILLAGER, point, 28);
      emitter.emit(
          ParticleTypes.SPORE_BLOSSOM_AIR,
          point.add(0, .05, 0),
          i % 2 == 0 ? NATURAL_LIFETIME : 30);
      if (i % 3 == 0) emitter.emit(ParticleTypes.COMPOSTER, point, 28);
    }
    if (age == 6)
      for (int branch = 0; branch < 5; branch++) {
        Vec3 base = start.add(dir.scale(7 + branch * .6));
        double sign = branch % 2 == 0 ? 1 : -1;
        for (int i = 1; i <= 6; i++)
          emitter.emit(
              ParticleTypes.COMPOSTER,
              base.add(right.scale(sign * i * .14)).add(up.scale(i * .03)),
              28);
      }
  }

  public static void hit(
      SpellId spell, Vec3 feet, float width, float height, int age, long seed, Emitter emitter) {
    if (age != 0 && age != 2) return;
    double radius = Math.max(width * .5 + .12, .25);
    double bodyHeight = Math.max(height, .4);
    double rotation = RandomSource.create(seed).nextDouble() * Math.PI * 2 + age * .3;
    for (int i = 0; i < 8; i++) {
      double angle = rotation + Math.PI * 2 * i / 8;
      double y = bodyHeight * (.25 + (i % 3) * .2);
      emitter.emit(
          particle(spell), feet.add(Math.cos(angle) * radius, y, Math.sin(angle) * radius), 18);
    }
  }

  private static void ring(
      Vec3 center, double radius, int count, ParticleOptions type, int lifetime, Emitter emitter) {
    for (int i = 0; i < count; i++) {
      double angle = Math.PI * 2 * i / count;
      emitter.emit(
          type, center.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius), lifetime);
    }
  }
}
