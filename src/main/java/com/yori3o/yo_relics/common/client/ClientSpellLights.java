package com.yori3o.yo_relics.common.client;

import com.yori3o.yo_relics.common.config.ClientConfig;
import com.yori3o.yo_relics.common.network.*;
import com.yori3o.yo_relics.common.spell.SpellId;
import com.yori3o.yo_relics.common.util.SpellLightRules;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Local, transient emission sources. No blocks or server light data are edited. */
public final class ClientSpellLights {
  private static final int MAX_LIGHTS = 32;

  private record Light(SpellId spell, Vec3 position, int entityId, boolean hit, int born) {}

  private static final ArrayDeque<Light> LIGHTS = new ArrayDeque<>();
  private static volatile ClientLevel boundLevel;
  private static volatile Map<Long, Integer> emission = Map.of();
  private static int ticks;

  private ClientSpellLights() {}

  public static int emission(ClientLevel level, long position) {
    return level == boundLevel ? emission.getOrDefault(position, 0) : 0;
  }

  public static void cast(ClientLevel level, SpellEffectPayload event) {
    add(level, event.spell(), event.origin(), -1, false);
  }

  public static void hit(ClientLevel level, SpellHitPayload event) {
    add(level, event.spell(), event.position(), event.entityId(), true);
  }

  private static void add(
      ClientLevel level, SpellId spell, Vec3 position, int entityId, boolean hit) {
    if (boundLevel != level) {
      clear();
      boundLevel = level;
      ticks = 0;
    }
    while (LIGHTS.size() >= MAX_LIGHTS) LIGHTS.removeFirst();
    LIGHTS.addLast(new Light(spell, position, entityId, hit, ticks));
    refresh(level);
  }

  public static void tick(ClientLevel level) {
    if (boundLevel != level) {
      clear();
      boundLevel = level;
      ticks = 0;
    }
    ticks++;
    LIGHTS.removeIf(
        light ->
            ticks - light.born()
                >= (light.hit() ? SpellLightRules.HIT_DURATION : SpellLightRules.CAST_DURATION));
    // Quantized light only needs work when a source changes; refresh twice per 4 ticks.
    if (ticks % 2 == 0) refresh(level);
  }

  private static void refresh(ClientLevel level) {
    var mc = Minecraft.getInstance();
    var config = ClientConfig.HANDLER.instance();
    var next = new HashMap<Long, Integer>();
    float density =
        Float.isFinite(config.spellParticleDensity)
            ? Math.clamp(config.spellParticleDensity, 0, 1)
            : 0;
    float particleSetting =
        switch (mc.options.particles().get()) {
          case MINIMAL -> 0f;
          case DECREASED -> .5f;
          default -> 1f;
        };
    if (config.spellLighting && mc.player != null)
      for (var light : LIGHTS) {
        int age = ticks - light.born();
        int raw =
            light.hit()
                ? SpellLightRules.hitLevel(age, light.spell() != SpellId.FIRE)
                : SpellLightRules.castLevel(age, light.spell() != SpellId.FIRE);
        int value =
            SpellLightRules.strength(raw, config.spellLightStrength * density * particleSetting);
        if (value == 0) continue;
        Vec3 position = light.position();
        if (light.hit()) {
          var target = level.getEntity(light.entityId());
          if (target != null && !target.isRemoved()) position = target.position();
        }
        if (mc.player.distanceToSqr(position) > 32 * 32) continue;
        BlockPos pos = BlockPos.containing(position.add(0, .75, 0));
        if (!level.hasChunkAt(pos)) continue;
        // Do not turn a solid wall into a luminous block.
        if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
          pos = pos.above();
          if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) continue;
        }
        next.merge(pos.asLong(), value, Math::max);
      }
    publish(level, Map.copyOf(next), ticks % 4 == 0);
  }

  private static void publish(ClientLevel level, Map<Long, Integer> next, boolean heartbeat) {
    var previous = emission;
    if (previous.equals(next) && !heartbeat) return;
    emission = next;
    var changed = new HashSet<Long>();
    for (var key : previous.keySet())
      if (!Objects.equals(previous.get(key), next.get(key))) changed.add(key);
    for (var key : next.keySet())
      if (heartbeat || !Objects.equals(previous.get(key), next.get(key))) changed.add(key);
    var engine = level.getChunkSource().getLightEngine();
    for (var key : changed) {
      var pos = BlockPos.of(key);
      if (level.hasChunkAt(pos)) engine.checkBlock(pos);
    }
    if (!changed.isEmpty()) engine.runLightUpdates();
  }

  public static void clear() {
    var previousLevel = boundLevel;
    LIGHTS.clear();
    if (previousLevel != null) publish(previousLevel, Map.of(), false);
    emission = Map.of();
    boundLevel = null;
  }
}
