package com.yori3o.yo_relics.common.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class EventsHandler {

  public static boolean canAppliedDamage(LivingEntity entity, DamageSource source) {
    return ServerEvents.netheriteShieldCheck(entity, source)
        && ServerEvents.frostyShieldCheck(entity, source);
  }

  public static void onAppliedDamage(LivingEntity entity, DamageSource source) {
    com.yori3o.yo_relics.common.server.AbilityState.recordDamage(entity, source);
    ServerEvents.witchVialCheckAttack(entity, source);
    ServerEvents.frostyShieldCheckAttack(entity, source);
  }

  public static void onPlayerJoin(Player player) {
    // Old amplified /kill damage could leave a saved player with NaN health.
    if (!Float.isFinite(player.getHealth())) player.setHealth(player.getMaxHealth());
    com.yori3o.yo_relics.common.accessory.ManagedRelicModifiers.rebuild(player);
    ServerEvents.giveCrimsonCovenantRing(player);
    ServerEvents.checkVoidAmuletCooldown(player);
    ServerEvents.checkCrimsonCovenantRingIsEquipped(player);
    if (player instanceof ServerPlayer serverPlayer)
      com.yori3o.yo_relics.common.server.AbilityState.sync(serverPlayer, true);
  }

  public static void afterRespawn(
      ServerPlayer oldServerPlayer, ServerPlayer serverPlayer, boolean alive) {
    ServerEvents.copyAdditionalData(oldServerPlayer, serverPlayer);
    com.yori3o.yo_relics.common.accessory.ManagedRelicModifiers.rebuild(serverPlayer);
    if (!alive) ServerEvents.decreasePlayerHealthAfterDeath(oldServerPlayer, serverPlayer);
    com.yori3o.yo_relics.common.server.AbilityState.replacePlayer(
        oldServerPlayer, serverPlayer, alive);
    com.yori3o.yo_relics.common.accessory.ManagedRelicModifiers.forget(oldServerPlayer);
  }

  public static void serverStartTick(net.minecraft.server.MinecraftServer server) {
    ServerEvents.tickAbilities(server);
  }
}
