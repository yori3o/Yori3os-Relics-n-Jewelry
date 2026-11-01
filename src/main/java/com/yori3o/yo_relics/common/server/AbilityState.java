package com.yori3o.yo_relics.common.server;

import com.yori3o.yo_relics.common.accessory.Equipment;
import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.network.*;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;

/** Session-only server state. Never saved to NBT/components/config or retained by UUID. */
public final class AbilityState {
  private static final Map<ServerPlayer, AbilityState> STATES = new WeakHashMap<>();
  private long nextSpell = Long.MIN_VALUE, nextDash = Long.MIN_VALUE;
  private long lastAttack = Long.MIN_VALUE / 2, lastHurt = Long.MIN_VALUE / 2;
  private int spellDuration, dashDuration, lastRequest;
  private float rage;
  private boolean usingRage, deathHandled;

  private static AbilityState of(ServerPlayer player) {
    return STATES.computeIfAbsent(player, ignored -> new AbilityState());
  }

  private static long now(ServerPlayer player) {
    return ((ServerLevel) player.level()).getServer().overworld().getGameTime();
  }

  public static void forget(ServerPlayer player) {
    STATES.remove(player);
    RageServerHandler.stopRageForPlayer(player);
  }

  public static void died(ServerPlayer player) {
    var state = of(player);
    state.nextDash = state.nextSpell = Long.MIN_VALUE;
    state.dashDuration = state.spellDuration = 0;
    state.lastAttack = state.lastHurt = Long.MIN_VALUE / 2;
    state.deathHandled = true;
    clearRage(player);
    sync(player, true);
  }

  public static void clearRage(ServerPlayer player) {
    var state = of(player);
    state.rage = 0;
    state.usingRage = false;
    RageServerHandler.stopRageForPlayer(player);
  }

  public static void replacePlayer(ServerPlayer oldPlayer, ServerPlayer player, boolean alive) {
    var previous = STATES.remove(oldPlayer);
    RageServerHandler.stopRageForPlayer(oldPlayer);
    if (alive && previous != null) {
      STATES.put(player, previous);
      if (previous.usingRage) RageServerHandler.activeRageForPlayer(player);
    } else {
      STATES.remove(player);
      RageServerHandler.stopRageForPlayer(player);
    }
    sync(player, true);
  }

  public static boolean acceptRequest(ServerPlayer player, int requestId) {
    if (requestId <= 0 || player.isRemoved()) return false;
    var state = of(player);
    if (requestId <= state.lastRequest) return false;
    state.lastRequest = requestId;
    return true;
  }

  public static boolean trySpell(ServerPlayer player, int cooldown) {
    var state = of(player);
    long time = now(player);
    if (time < state.nextSpell) return false;
    state.spellDuration = Math.max(1, cooldown);
    state.nextSpell = time + state.spellDuration;
    return true;
  }

  public static boolean tryDash(ServerPlayer player) {
    if (!player.isAlive() || player.isSpectator()) return false;
    var equipment = Equipment.of(player);
    var rules = GameRules.server();
    int cooldown;
    if (equipment.isEquipped(ItemRegistry.CELESTIAL_AEGIS.get()))
      cooldown = rules.dashCelestialAegisCooldown;
    else if (equipment.isEquipped(ItemRegistry.DISTORTED_SHIELD.get()))
      cooldown = rules.dashDistortedShieldCooldown;
    else return false;
    var state = of(player);
    long time = now(player);
    if (time < state.nextDash) return false;
    state.dashDuration = Math.max(1, cooldown * 20);
    state.nextDash = time + state.dashDuration;
    return true;
  }

  public static void recordDamage(LivingEntity victim, DamageSource source) {
    if (victim instanceof ServerPlayer player) of(player).lastHurt = now(player);
    if (victim instanceof Monster
        && source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
        && source.getEntity() instanceof ServerPlayer player) of(player).lastAttack = now(player);
  }

  public static boolean tryRage(ServerPlayer player) {
    if (!player.isAlive()
        || player.isSpectator()
        || !Equipment.of(player).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING.get())) return false;
    var state = of(player);
    var rules = GameRules.server();
    if (state.rage < rules.rageMaximum * rules.rageActivationFraction || state.usingRage)
      return false;
    state.usingRage = true;
    RageServerHandler.activeRageForPlayer(player);
    return true;
  }

  public static AbilitySnapshot snapshot(ServerPlayer player) {
    var state = of(player);
    long time = now(player);
    boolean equipped =
        player.isAlive()
            && !player.isSpectator()
            && Equipment.of(player).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING.get());
    return new AbilitySnapshot(
        state.lastRequest,
        equipped,
        remaining(state.nextDash, time),
        state.dashDuration,
        remaining(state.nextSpell, time),
        state.spellDuration,
        equipped ? state.rage : 0,
        equipped && state.usingRage);
  }

  private static int remaining(long deadline, long time) {
    return deadline <= time ? 0 : (int) Math.min(Integer.MAX_VALUE, deadline - time);
  }

  public static void sync(ServerPlayer player, boolean reset) {
    if (player.connection == null) return;
    PlatformNetworkHelper.sendToPlayer(player, new AbilityStatePayload(snapshot(player), reset));
  }

  public static void tick(ServerPlayer player) {
    var state = of(player);
    var rules = GameRules.server();
    if (!player.isAlive()) {
      if (!state.deathHandled) died(player);
      return;
    }
    state.deathHandled = false;
    if (player.isSpectator()
        || !Equipment.of(player).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING.get()))
      clearRage(player);
    else if (state.usingRage) {
      state.rage = Math.max(0, Math.min(rules.rageMaximum, state.rage) - rules.rageCostPerTick);
      if (state.rage == 0) {
        state.usingRage = false;
        RageServerHandler.stopRageForPlayer(player);
      } else RageServerHandler.activeRageForPlayer(player);
    } else {
      long time = now(player);
      state.rage =
          com.yori3o.yo_relics.common.util.AbilityRules.rageCharge(
              state.rage, time - state.lastAttack, time - state.lastHurt, rules.rageMaximum);
    }
    if (player.tickCount % rules.rageSyncInterval == 0) sync(player, false);
  }
}
