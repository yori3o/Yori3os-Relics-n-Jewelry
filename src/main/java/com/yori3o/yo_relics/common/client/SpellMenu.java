package com.yori3o.yo_relics.common.client;

import com.yori3o.yo_relics.common.YoRelicsClient;
import com.yori3o.yo_relics.common.config.ClientConfig;
import com.yori3o.yo_relics.common.event.ClientEvents;
import com.yori3o.yo_relics.common.spell.*;
import com.yori3o.yo_relics.common.util.SelectionModel;
import net.minecraft.client.Minecraft;

public final class SpellMenu {
  public static final SelectionModel<SpellId> SELECTION = new SelectionModel<>();
  private static SpellId remembered;

  private SpellMenu() {}

  public static void press() {
    var player = Minecraft.getInstance().player;
    if (player == null) return;
    SELECTION.open(
        Spells.available(player),
        ClientConfig.HANDLER.instance().rememberSpellSelection ? remembered : null);
  }

  public static void tick() {
    var player = Minecraft.getInstance().player;
    if (SELECTION.isOpen() && player != null) SELECTION.reconcile(Spells.available(player));
  }

  public static void release() {
    if (!SELECTION.isOpen()) return;
    var player = Minecraft.getInstance().player;
    if (player != null) SELECTION.reconcile(Spells.available(player));
    var selected = SELECTION.isOpen() ? SELECTION.selected() : null;
    SELECTION.close();
    if (selected != null) {
      remembered = selected;
      ClientAbilities.cast(selected);
    }
  }

  public static boolean scroll(double amount) {
    if (!ClientEvents.canUseAbilities() || !YoRelicsClient.SPELL.isDown()) return false;
    return SELECTION.scroll(ClientConfig.HANDLER.instance().invertSpellScroll ? -amount : amount);
  }

  public static void cancel() {
    SELECTION.close();
  }

  public static void reset() {
    SELECTION.reset();
    remembered = null;
  }
}
