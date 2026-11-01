package com.yori3o.yo_relics.common.client;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
//? } else {
/*import net.minecraft.client.gui.GuiGraphics;
*///? }
public final class GuiDraw {
    //? if >=26.1 {
    public static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }
    public static void centeredText(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color) { graphics.centeredText(font, text, x, y, color); }
    //? } else {
    /*public static void blit(GuiGraphics graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        graphics.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }
    public static void centeredText(GuiGraphics graphics, Font font, String text, int x, int y, int color) { graphics.drawCenteredString(font, text, x, y, color); }
    *///? }
}
