//? if neoforge {
/*package com.yori3o.yo_relics.neoforge;
import com.yori3o.yo_relics.common.*;
import com.yori3o.yo_relics.common.event.*;
import com.yori3o.yo_relics.common.client.gui.*;
import com.yori3o.yo_relics.common.config.ConfigScreenFactory;
import com.yori3o.yo_relics.impl.PlatformKeyMappingRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
@EventBusSubscriber(modid = YoRelics.MOD_ID, value = Dist.CLIENT)
public final class YoRelicsNeoForgeClient {
 @SubscribeEvent public static void keys(RegisterKeyMappingsEvent event) {
  YoRelicsClient.clientInit();
  PlatformKeyMappingRegistry.KEYS.forEach(event::register);
  ModList.get().getModContainerById(YoRelics.MOD_ID).orElseThrow().registerExtensionPoint(IConfigScreenFactory.class, (container, parent) -> ConfigScreenFactory.create(parent));
 }
 @SubscribeEvent public static void tick(ClientTickEvent.Pre event) {
  var mc = Minecraft.getInstance();
  if (mc.level != null && mc.player != null) { ClientEvents.clientTick(); ClientEvents.rageTick(mc.level); }
 }
 @SubscribeEvent public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) { ClientEvents.clearRageData(); }
 @SubscribeEvent public static void hud(RegisterGuiLayersEvent event) {
  event.registerAboveAll(Identifier.fromNamespaceAndPath("yo_relics", "spell_menu"), SpellMenuWidget::extractRenderState);
  event.registerAboveAll(Identifier.fromNamespaceAndPath("yo_relics", "dash"), DashCooldownWidget::extractRenderState);
  event.registerAboveAll(Identifier.fromNamespaceAndPath("yo_relics", "void"), VoidAmuletCooldownWidget::extractRenderState);
  event.registerAboveAll(Identifier.fromNamespaceAndPath("yo_relics", "rage"), RageBarWidget::extractRenderState);
  event.registerAboveAll(Identifier.fromNamespaceAndPath("yo_relics", "spell"), SpellCooldownWidget::extractRenderState);
 }
}
*///? }
