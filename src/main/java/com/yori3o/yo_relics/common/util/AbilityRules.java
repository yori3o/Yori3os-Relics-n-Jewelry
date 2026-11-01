package com.yori3o.yo_relics.common.util;

/** Pure rules shared by gameplay and regression tests. */
public final class AbilityRules {
  /** Preserve vanilla's finite damage range, even when a large hit is amplified. */
  public static float scaleDamage(float damage, double multiplier) {
    if (Float.isNaN(damage) || damage <= 0) return 0;
    if (!Double.isFinite(multiplier)) multiplier = 1;
    if (multiplier <= 0) return 0;
    return (float) Math.min((double) damage * multiplier, Float.MAX_VALUE);
  }

  private AbilityRules() {}

  public static boolean validDashInput(float forward, float strafe) {
    return Float.isFinite(forward)
        && Float.isFinite(strafe)
        && Math.abs(forward) <= 1
        && Math.abs(strafe) <= 1
        && (forward != 0 || strafe != 0);
  }

  public static double healthChange(double health, double requested, double minimum) {
    return Math.max(requested, Math.min(0, minimum - health));
  }

  public static double directionalSpeed(double current, double dash) {
    return dash == 0 ? current : dash > 0 ? Math.max(current, dash) : Math.min(current, dash);
  }

  public static float rageCharge(float current, long sinceAttack, long sinceHurt) {
    return rageCharge(current, sinceAttack, sinceHurt, 1200);
  }

  public static float rageCharge(float current, long sinceAttack, long sinceHurt, float maximum) {
    current = Math.clamp(current, 0, maximum);
    if (sinceAttack < 300 && sinceHurt < 900) return Math.min(maximum, current + 1);
    if (!(sinceAttack < 900 && sinceHurt < 1500)) return Math.max(0, current - 1);
    return current;
  }
}
