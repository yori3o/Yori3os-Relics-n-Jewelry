package com.yori3o.yo_relics.common.client;

import com.yori3o.yo_relics.common.config.GameRules;
import net.minecraft.client.Minecraft;

/** Transient counters do not depend on a dimension's clock or the current player entity's age. */
public final class CooldownHandler {
  public static boolean dashBarActive, voidBarActive, spellBarActive;
  public static long voidAmuletLastUse = -9999;
  private static int dashRemaining, dashDuration, spellRemaining, spellDuration;

  private CooldownHandler() {}

  public static boolean dashReady() {
    return dashRemaining == 0;
  }

  public static boolean spellReady() {
    return spellRemaining == 0;
  }

  public static void tick() {
    if (dashRemaining > 0) dashRemaining--;
    if (spellRemaining > 0) spellRemaining--;
  }

  public static void setDash(int remaining, int duration) {
    dashDuration = Math.max(0, duration);
    dashRemaining = Math.clamp(remaining, 0, dashDuration);
    WidgetsHandler.setActiveDashWidget(dashRemaining > 0);
  }

  public static void setSpell(int remaining, int duration) {
    spellDuration = Math.max(0, duration);
    spellRemaining = Math.clamp(remaining, 0, spellDuration);
    WidgetsHandler.setActiveSpellWidget(spellRemaining > 0);
  }

  private static float remaining(int ticks, int duration, boolean percent) {
    return duration <= 0 ? 0 : percent ? ticks / (float) duration : ticks / 20f;
  }

  public static float getDashCooldownLeft(boolean percent) {
    return remaining(dashRemaining, dashDuration, percent);
  }

  public static float getSpellCooldownLeft(boolean percent) {
    return remaining(spellRemaining, spellDuration, percent);
  }

  public static float getVoidCooldownLeft(boolean percent) {
    var player = Minecraft.getInstance().player;
    if (player == null) return 0;
    int duration = GameRules.client().voidAmuletCooldown * 20;
    int left =
        (int)
            Math.clamp(duration - (player.level().getGameTime() - voidAmuletLastUse), 0, duration);
    return remaining(left, duration, percent);
  }

  public static void resetAbilities() {
    setDash(0, 0);
    setSpell(0, 0);
  }

  public static void reset() {
    resetAbilities();
    voidAmuletLastUse = -9999;
    WidgetsHandler.setActiveVoidWidget(false);
  }
}
