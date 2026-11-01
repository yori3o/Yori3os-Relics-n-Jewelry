package com.yori3o.yo_relics.common.client.gui;

import com.yori3o.yo_relics.common.client.CooldownHandler;
import com.yori3o.yo_relics.common.client.WidgetsHandler;
import com.yori3o.yo_relics.common.config.ClientConfig;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? } else {
/*import net.minecraft.client.gui.GuiGraphics;
*///? }

import net.minecraft.resources.Identifier;

public class VoidAmuletCooldownWidget {

    private static final Identifier BG =
            Identifier.fromNamespaceAndPath("yo_relics", "textures/gui/bars/void_amulet_cooldown_bg.png");
    private static final Identifier FILL =
            Identifier.fromNamespaceAndPath("yo_relics", "textures/gui/bars/void_amulet_cooldown_fill.png");

    private static final int width_texture = 8;
    private static final int height_texture = 32;
    private static final int scale = 2;
    
    private static final boolean on_the_right = true;
    private static final int indent_y = 10;
    private static int indent_x = 0;
    private static int space = 10;

    private static final int fill_indent = 2;

    private static int BAR_NUMBER = 1;

    //? if >=26.1 {
    public static void extractRenderState(GuiGraphicsExtractor GuiGraphicsExtractor, DeltaTracker tickDelta)
    //? } else {
    /*public static void extractRenderState(GuiGraphics GuiGraphicsExtractor, DeltaTracker tickDelta)
    *///? }
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (!CooldownHandler.voidBarActive) return;

        if (!ClientConfig.HANDLER.instance().cooldownBarsEnabled) return;

        if (mc.options.showSubtitles().get() && on_the_right) {
            indent_x = 144;
        } else {
            indent_x = 0;
        }

        int index = 1;
        for (Integer i : WidgetsHandler.activeWidgetsList) {
            if (i.equals(WidgetsHandler.VOID_BAR_ID)) {
                BAR_NUMBER = index;
                break;
            }
            index++;
        }

        // === percent of cooldown remain time ===
        // the more time has passed, the smaller this value is
        float percent = CooldownHandler.getVoidCooldownLeft(true); // from 0 to 1
    
        if (percent <= 0) {
            WidgetsHandler.setActiveVoidWidget(false);
            return;
        }

        // === gui variables ===
        int y = mc.getWindow().getGuiScaledHeight() - indent_y - (height_texture * scale);
        int x;
        if (on_the_right) {
            x = mc.getWindow().getGuiScaledWidth() - (indent_x + (BAR_NUMBER * (space + (width_texture * scale))));
        } else {
            x = indent_x + ( (space + (width_texture * scale)) * (BAR_NUMBER - 1) );
        }

        int width = width_texture * scale;
        int height = height_texture * scale;

        // -- fill --
        int width_fill = (width_texture - (fill_indent * 2)) * scale;
        int height_fill = (height_texture - (fill_indent * 2)) * scale;

        int x_fill = x + (fill_indent * scale);
        int y_fill = y + (fill_indent * scale);
        
        int y_fill_corrected = (int) (y_fill + ((1f - percent) * height_fill));
        int yOffset = (y_fill_corrected - y_fill);
        int height_fill_corrected = height_fill - yOffset;

        // === render ===
        com.yori3o.yo_relics.common.client.GuiDraw.blit(GuiGraphicsExtractor, BG, x, y, 0, 0,
            width, height, width, height);
            
        com.yori3o.yo_relics.common.client.GuiDraw.blit(GuiGraphicsExtractor, FILL, x_fill, y_fill_corrected, 0, yOffset,
            width_fill, height_fill_corrected, width_fill, height_fill);

        if (ClientConfig.HANDLER.instance().timeLeftOnCooldownBars) {
            float secondsLeft = CooldownHandler.getVoidCooldownLeft(false);
            String label = String.valueOf(((int)(secondsLeft * 10)) / 10f);
            com.yori3o.yo_relics.common.client.GuiDraw.centeredText(GuiGraphicsExtractor,mc.font, label, x + (width / 2), y - 8, 0xCCFFFFFF);
        }

    }

}