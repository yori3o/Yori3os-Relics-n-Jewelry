package com.yori3o.yo_relics.common.util;

public final class XpUtil {
  private XpUtil() {}

  public static int getTotalXp(int level, float progress) {
    long n = Math.max(0, level);
    double base =
        n <= 16
            ? n * (double) n + 6 * n
            : n <= 31 ? 2.5 * n * n - 40.5 * n + 360 : 4.5 * n * n - 162.5 * n + 2220;
    double next = n >= 30 ? 112 + (n - 30) * 9 : n >= 15 ? 37 + (n - 15) * 5 : 7 + n * 2;
    float fraction = Float.isFinite(progress) ? Math.max(0, Math.min(1, progress)) : 0;
    return (int) Math.min(Integer.MAX_VALUE, base + Math.round(fraction * next));
  }
}
