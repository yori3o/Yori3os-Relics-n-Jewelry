package com.yori3o.yo_relics.common.client;


import java.util.LinkedHashSet;



public class WidgetsHandler {

    public static LinkedHashSet<Integer> activeWidgetsList = new LinkedHashSet<>();

    public static final Integer VOID_BAR_ID = 1;
    public static final Integer DASH_BAR_ID = 2;
    public static final Integer RAGE_BAR_ID = 3;
    public static final Integer SPELL_BAR_ID = 4;
    public static final Integer WATER_BAR_ID = 5;

    public static void setActiveVoidWidget(boolean bool) {
        CooldownHandler.voidBarActive = bool;
        if (bool) {
            activeWidgetsList.add(VOID_BAR_ID);
        } else {
            activeWidgetsList.remove(VOID_BAR_ID);
        }
    }

    public static void setActiveDashWidget(boolean bool) {
        CooldownHandler.dashBarActive = bool;
        if (bool) {
            activeWidgetsList.add(DASH_BAR_ID);
        } else {
            activeWidgetsList.remove(DASH_BAR_ID);
        }
    }

    public static void setActiveRageWidget(boolean bool) {
        RageHandler.rageBarActive = bool;
        if (bool) {
            activeWidgetsList.add(RAGE_BAR_ID);
        } else {
            activeWidgetsList.remove(RAGE_BAR_ID);
        }
    }

    public static void setActiveSpellWidget(boolean bool) {
        CooldownHandler.spellBarActive = bool;
        if (bool) {
            activeWidgetsList.add(SPELL_BAR_ID);
        } else {
            activeWidgetsList.remove(SPELL_BAR_ID);
        }
    }

}