package com.yori3o.yo_relics.common.client.gui;
import com.yori3o.yo_relics.common.client.*;
import com.yori3o.yo_relics.common.config.*;
import com.yori3o.yo_relics.common.event.ClientEvents;
import com.yori3o.yo_relics.common.spell.Spells;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? } else {
/*import net.minecraft.client.gui.GuiGraphics;
*///? }
/** Small HUD selector; no Screen, cursor capture or pause is needed. */
public final class SpellMenuWidget {
 private SpellMenuWidget() {}
 //? if >=26.1 {
 public static void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta)
 //? } else {
 /*public static void extractRenderState(GuiGraphics graphics, DeltaTracker delta)
 *///? }
 {
  var mc = Minecraft.getInstance(); var selection = SpellMenu.SELECTION;
  if (!selection.isOpen() || !ClientEvents.canUseAbilities() || ClientEvents.hudHidden()) return;
  int x = mc.getWindow().getGuiScaledWidth() / 2;
  int height = mc.getWindow().getGuiScaledHeight();
  int line = mc.font.lineHeight + 3;
  int y = Math.clamp(height / 2 + ClientConfig.HANDLER.instance().spellMenuOffsetY, 0, Math.max(0, height - (selection.entries().size() + 1) * line));
  for (var spell : selection.entries()) {
   boolean selected = spell == selection.selected();
   String name = Component.translatable(spell.translationKey()).getString();
   GuiDraw.centeredText(graphics, mc.font, selected ? "> " + name + " <" : name, x, y, selected ? 0xFFFFCC66 : 0xFFAAAAAA);
   y += line;
  }
  var spell = selection.selected();
  String stats = Component.translatable("tooltip.yo_relics.selected_spell", String.format(java.util.Locale.ROOT, "%.1f", Spells.cooldown(mc.player, spell) / 20f), spell.xpCost(GameRules.client())).getString();
  GuiDraw.centeredText(graphics, mc.font, stats, x, y, 0xFFCCCCCC);
 }
}
