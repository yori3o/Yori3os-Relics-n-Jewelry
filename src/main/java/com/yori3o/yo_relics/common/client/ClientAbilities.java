package com.yori3o.yo_relics.common.client;
import com.yori3o.yo_relics.common.accessory.Equipment;
import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.network.*;
import com.yori3o.yo_relics.common.sound.SoundRegistry;
import com.yori3o.yo_relics.common.spell.*;
import com.yori3o.yo_relics.common.util.*;
import com.yori3o.yo_relics.impl.PlatformNetworkHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
public final class ClientAbilities {
 private ClientAbilities() {}
 public static void dash() {
  var mc = Minecraft.getInstance(); var player = mc.player;
  if (player == null || mc.getConnection() == null || ClientPredictions.pending(AbilityKind.DASH) || !CooldownHandler.dashReady()) return;
  var equipped = Equipment.of(player); var rules = GameRules.client();
  boolean aegis = equipped.isEquipped(ItemRegistry.CELESTIAL_AEGIS.get());
  if (!aegis && !equipped.isEquipped(ItemRegistry.DISTORTED_SHIELD.get())) return;
  if (!AbilityRules.validDashInput(player.zza, player.xxa) || !Dash.applyDashImpulse(player, aegis ? rules.aegisDashStrength : rules.dashStrength)) return;
  int cooldown = Math.max(1, (aegis ? rules.dashCelestialAegisCooldown : rules.dashDistortedShieldCooldown) * 20);
  CooldownHandler.setDash(cooldown, cooldown);
  int id = ClientPredictions.begin(AbilityKind.DASH, null);
  PlatformNetworkHelper.sendToServer(new DashPayload(id, player.zza, player.xxa));
 }
 public static void cast(SpellId spell) {
  var mc = Minecraft.getInstance(); var player = mc.player;
  if (player == null || mc.getConnection() == null || ClientPredictions.pending(AbilityKind.SPELL) || !CooldownHandler.spellReady() || !Spells.available(player).contains(spell)) return;
  int cost = spell.xpCost(GameRules.client());
  boolean free = player.isCreative() || Equipment.of(player).isEquipped(ItemRegistry.ANCIENT_WISDOM.get());
  if (!free && XpUtil.getTotalXp(player.experienceLevel, player.experienceProgress) < cost) { notEnoughXp(); return; }
  int cooldown = Spells.cooldown(player, spell); CooldownHandler.setSpell(cooldown, cooldown);
  int id = ClientPredictions.begin(AbilityKind.SPELL, null);
  PlatformNetworkHelper.sendToServer(new CastSpellPayload(id, spell));
 }
 public static void rage() {
  var mc = Minecraft.getInstance(); var rules = GameRules.client();
  if (mc.player == null || mc.getConnection() == null || ClientPredictions.pending(AbilityKind.RAGE) || !RageHandler.rageActive || RageHandler.usingRage || RageHandler.ragePoints < rules.rageMaximum * rules.rageActivationFraction) return;
  var sound = SimpleSoundInstance.forUI(SoundRegistry.RAGE_USED, 1f);
  mc.getSoundManager().play(sound); RageHandler.usingRage = true;
  int id = ClientPredictions.begin(AbilityKind.RAGE, sound);
  PlatformNetworkHelper.sendToServer(new RageUsedPayload(id));
 }
 public static void notEnoughXp() {
  var player = Minecraft.getInstance().player; if (player == null) return;
  var message = Component.translatable("message.yo_relics.not_enough_experience").withColor(0xFFBD1E1E);
  //? if >=26.1 {
  player.sendOverlayMessage(message);
  //? } else {
  /*player.displayClientMessage(message, true);
  *///? }
 }
}
