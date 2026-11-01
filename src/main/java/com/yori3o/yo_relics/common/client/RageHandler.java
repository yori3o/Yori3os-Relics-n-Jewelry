package com.yori3o.yo_relics.common.client;

import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.sound.SoundRegistry;
import com.yori3o.yo_relics.common.util.AbilityRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;

/** HUD prediction; gameplay rage and bonuses are owned by AbilityState on the server. */
public final class RageHandler {
  public static boolean rageActive, rageBarActive, fillSoundPlayed, usingRage;
  public static float rageBarFillAmount, ragePoints;
  private static long clock;
  private static long lastAttackTick = Long.MIN_VALUE / 2, lastDamageTakenTick = Long.MIN_VALUE / 2;

  private RageHandler() {}

  public static void updateBarFillAmount() {
    rageBarFillAmount = Math.clamp(ragePoints / GameRules.client().rageMaximum, 0, 1);
    WidgetsHandler.setActiveRageWidget(rageBarFillAmount > 0);
    if (rageBarFillAmount >= 1 && !fillSoundPlayed)
      Minecraft.getInstance()
          .getSoundManager()
          .play(SimpleSoundInstance.forUI(SoundRegistry.RAGE_FILLED, 1f));
    fillSoundPlayed = rageBarFillAmount >= 1;
  }

  public static void tick(ClientLevel level) {
    if (Minecraft.getInstance().isPaused()) return;
    clock++;
    if (!rageActive) return;
    var rules = GameRules.client();
    if (usingRage) {
      ragePoints = Math.max(0, ragePoints - rules.rageCostPerTick);
      if (ragePoints == 0) usingRage = false;
    } else
      ragePoints =
          AbilityRules.rageCharge(
              ragePoints, clock - lastAttackTick, clock - lastDamageTakenTick, rules.rageMaximum);
    updateBarFillAmount();
  }

  public static void playerAttack(ClientLevel level) {
    lastAttackTick = clock;
  }

  public static void playerDamageTaken(ClientLevel level) {
    lastDamageTakenTick = clock;
  }

  public static void clearData() {
    rageActive = usingRage = fillSoundPlayed = false;
    ragePoints = 0;
    lastAttackTick = lastDamageTakenTick = Long.MIN_VALUE / 2;
    updateBarFillAmount();
  }
}
