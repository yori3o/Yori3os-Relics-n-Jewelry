package com.yori3o.yo_relics.common.event;
import com.yori3o.yo_relics.common.YoRelicsClient;
import com.yori3o.yo_relics.common.client.*;
import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.sound.SoundRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
public final class ClientEvents {
 private static boolean useRageKeyWasDown, dashKeyWasDown, spellKeyWasDown;
 private static final com.yori3o.yo_relics.common.util.EquipSoundState RING_SOUND = new com.yori3o.yo_relics.common.util.EquipSoundState();
 private ClientEvents() {}
 public static void rageTick(ClientLevel level) { if (!Minecraft.getInstance().isPaused()) { RageHandler.tick(level); ClientSpellEffects.tick(level); ClientSpellLights.tick(level); } }
 public static boolean hudHidden() {
  //? if >=26.2 {
  return Minecraft.getInstance().gui.hud.isHidden();
  //? } else {
  /*return Minecraft.getInstance().options.hideGui;
  *///? }
 }
 public static boolean canUseAbilities() {
  var mc = Minecraft.getInstance();
  //? if >=26.2 {
  boolean screenClosed = mc.gui.screen() == null;
  //? } else {
  /*boolean screenClosed = mc.screen == null;
  *///? }
  return mc.player != null && mc.level != null && screenClosed && mc.player.isAlive() && !mc.player.isSpectator();
 }
 public static void clientTick() {
  var mc = Minecraft.getInstance();
  if (mc.player == null || mc.level == null) { SpellMenu.cancel(); return; }
  if (!mc.isPaused()) CooldownHandler.tick();
  boolean rage = YoRelicsClient.USE_RAGE.isDown(), dash = YoRelicsClient.DASH.isDown(), spell = YoRelicsClient.SPELL.isDown();
  if (canUseAbilities()) {
   if (rage && !useRageKeyWasDown) ClientAbilities.rage();
   if (dash && !dashKeyWasDown) ClientAbilities.dash();
   if (spell && !spellKeyWasDown) SpellMenu.press();
   SpellMenu.tick();
   if (!spell && spellKeyWasDown) SpellMenu.release();
  } else SpellMenu.cancel();
  useRageKeyWasDown = rage; dashKeyWasDown = dash; spellKeyWasDown = spell;
 }
 public static void clearRageData() {
  RING_SOUND.reset();
  ClientSpellEffects.clear(); ClientPredictions.clear(); SpellMenu.reset(); RageHandler.clearData(); CooldownHandler.reset(); WidgetsHandler.activeWidgetsList.clear();
  useRageKeyWasDown = dashKeyWasDown = spellKeyWasDown = false;
  GameRules.resetClient();
 }
    public static void setHardMode(boolean bool) {
        var player = Minecraft.getInstance().player;
        boolean play = RING_SOUND.update(bool, player != null && player.isAlive());
        if (play && player != null && !player.isCreative()) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundRegistry.CRIMSON_COVENANT_RING_EQUIPPED, 1.0f, 0.55f));
        }
        syncHardMode(bool);
    }
    /** Ability snapshots restore HUD state without announcing an equipment action. */
    public static void syncHardMode(boolean bool) {
        if (!bool) { RageHandler.clearData(); return; }
        RageHandler.rageActive = bool;
        WidgetsHandler.setActiveRageWidget(bool);
    }
}
