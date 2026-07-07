package com.yori3o.yo_relics.common.util;


public class XpUtil {

    public static int getTotalXp(int level, float progress) {
        int xp = 0;

        for (int i = 0; i < level; i++) {
            xp += getXpForNextLevel(i);
        }

        xp += Math.round(progress * getXpForNextLevel(level));

        return xp;
    }

    private static final int getXpForNextLevel(int lvl) {
        if (lvl >= 30) {
            return 112 + (lvl - 30) * 9;
        } else if (lvl >= 15) {
            return 37 + (lvl - 15) * 5;
        } else {
            return 7 + lvl * 2;
        }
    }

}
