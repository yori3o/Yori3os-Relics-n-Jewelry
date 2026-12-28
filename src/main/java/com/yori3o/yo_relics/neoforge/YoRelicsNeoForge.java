//? if neoforge {
/*package com.yori3o.yo_relics.neoforge;
import com.yori3o.yo_relics.common.*;
import com.yori3o.yo_relics.common.event.*;
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.network.*;
import com.yori3o.yo_relics.impl.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
@Mod(YoRelics.MOD_ID)
public final class YoRelicsNeoForge {
 public YoRelicsNeoForge(IEventBus bus) {
  new YoRelics().init();
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerAboutToStartEvent event) -> com.yori3o.yo_relics.common.config.GameRules.updateFromConfig());
  PlatformRegistries.attach(bus);
  //? if >=26.1 {
  bus.addListener((net.neoforged.neoforge.registries.RegisterEvent event) -> {
   if (event.getRegistryKey().equals(net.minecraft.core.registries.Registries.ATTRIBUTE)) {
    EquipmentPlatform.registerSlotAttributes();
   }
  });
  //? }

  bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent event) -> {
   com.yori3o.yo_relics.common.init.AttributeRegistry.all().forEach(attribute -> event.add(net.minecraft.world.entity.EntityType.PLAYER, attribute));
  });
  CreativeTabRegistry.attach(bus);
  bus.addListener(PlatformSoundRegistry::onRegister);
  bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(EquipmentPlatform::register));
  bus.addListener((RegisterPayloadHandlersEvent event) -> {
   PlatformNetworkHelper.init(event);
   ServerPacketReceiver.registerPackets();
   ClientPacketReceiver.registerPackets();
  });
  NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
   if (event.getEntity() instanceof ServerPlayer player) com.yori3o.yo_relics.common.server.AbilityState.forget(player);
  });
  NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
   if (event.getEntity() instanceof ServerPlayer player) {
    //? if >=26.1 {
    if (net.neoforged.fml.ModList.get().isLoaded("curios")) ModernCurios.returnLegacyFootwear(player);
    //? }
    ServerSender.sendCommonConfig(player, com.yori3o.yo_relics.common.config.GameRules.server());
    EventsHandler.onPlayerJoin(player);
   }
  });
  NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> {
   if (event.getEntity() instanceof ServerPlayer player) EventsHandler.onPlayerJoin(player);
  });
  // Curios copies its kept inventory at NORMAL priority. Rebuild only after that copy.
  NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (PlayerEvent.Clone event) -> {
   if (event.getOriginal() instanceof ServerPlayer oldPlayer && event.getEntity() instanceof ServerPlayer newPlayer) {
    EventsHandler.afterRespawn(oldPlayer, newPlayer, !event.isWasDeath());
   }
  });
  NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent event) -> {
   if (!EventsHandler.canAppliedDamage(event.getEntity(), event.getSource())) event.setCanceled(true);
  });
  NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post event) -> {
   if (event.getHealthDamage() > 0) EventsHandler.onAppliedDamage(event.getEntity(), event.getSource());
  });
  NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre event) -> {
   EventsHandler.serverStartTick(event.getServer());
  });
 }
}
*///? }
