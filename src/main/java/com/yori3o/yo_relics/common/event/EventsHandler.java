package com.yori3o.yo_relics.common.event;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;



public class EventsHandler {

	public static boolean canAppliedDamage(LivingEntity entity, DamageSource source) {
        return Events.netheriteShieldCheck(entity, source) && Events.frostyShieldCheck(entity, source);
	}

    public static void onAppliedDamage(LivingEntity entity, DamageSource source) {
        Events.witchVialCheckAttack(entity, source);
        Events.frostyShieldCheckAttack(entity, source);
	}

    public static void onPlayerJoin(Player player) {
        Events.giveCrimsonCovenantRing(player);
        Events.checkVoidAmuletCooldown(player);
        Events.checkCrimsonCovenantRingIsEquipped(player);
	}

    public static void clientJoin(Player player) {
        Events.updateSpellbooksAttributes();
	}

    public static void clientDisconnect() {
        Events.clearRageData();
	}

    public static void clientWorldTick(ClientLevel clientLevel) {
        Events.rageTick(clientLevel);
	}

    public static void clientTick() {
        Events.clientTick();
	}

    public static void afterRespawn(ServerPlayer oldServerPlayer, ServerPlayer serverPlayer) {
        Events.decreasePlayerHealthAfterDeath(oldServerPlayer, serverPlayer);
        Events.copyAdditionalData(oldServerPlayer, serverPlayer);
	}

    public static void serverWorldStartTick(ServerLevel serverLevel) {
        Events.tickSpellParticleManagers(serverLevel);
	}

}