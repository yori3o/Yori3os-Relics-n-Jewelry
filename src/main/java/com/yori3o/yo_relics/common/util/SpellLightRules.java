package com.yori3o.yo_relics.common.util;

/** Timer profile matching SpellVisuals' eight passes and 24-tick fire/ice particles. */
public final class SpellLightRules {
  public static final int CAST_DURATION = 32;
  public static final int HIT_DURATION = 20;

  private SpellLightRules() {}

  public static int castLevel(int age, boolean frost) {
    if (age < 0 || age >= CAST_DURATION) return 0;
    int alive = 0;
    if (age < 24) alive += frost ? 10 : 8;
    for (int pass = 0; pass < 8; pass++) if (age >= pass && age < pass + 24) alive += 30 + pass * 6;
    if (frost)
      for (int column = 0; column < 7; column++)
        for (int growth = 0; growth < 6; growth++) {
          int birth = column % 3 + growth;
          if (age >= birth && age < birth + 24) alive++;
        }
    int peak = frost ? 460 : 416;
    int level = (int) Math.ceil(14.0 * alive / peak);
    return frost ? (level + 1) / 2 : level;
  }

  public static int hitLevel(int age, boolean frost) {
    if (age < 0 || age >= HIT_DURATION) return 0;
    int level = age < 2 || age >= 18 ? 3 : 6;
    return frost ? (level + 1) / 2 : level;
  }

  public static int strength(int level, float strength) {
    if (!Float.isFinite(strength)) return 0;
    return Math.clamp(Math.round(level * Math.clamp(strength, 0, 1)), 0, 15);
  }
}
