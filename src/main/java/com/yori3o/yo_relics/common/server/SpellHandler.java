package com.yori3o.yo_relics.common.server;

import com.yori3o.yo_relics.common.accessory.Equipment;
import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.network.ActionOutcome;
import com.yori3o.yo_relics.common.server.spells.fire.*;
import com.yori3o.yo_relics.common.server.spells.frosty.*;
import com.yori3o.yo_relics.common.server.spells.nature.*;
import com.yori3o.yo_relics.common.spell.*;
import com.yori3o.yo_relics.common.util.XpUtil;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;

public final class SpellHandler {
  private SpellHandler() {}

  public static ActionOutcome spellCast(SpellId spell, ServerPlayer player) {
    if (!player.isAlive() || player.isSpectator() || player.isRemoved())
      return ActionOutcome.NOT_ALIVE;
    if (!Spells.available(player).contains(spell)) return ActionOutcome.NOT_EQUIPPED;
    int cost = spell.xpCost(GameRules.server());
    boolean free =
        player.isCreative() || Equipment.of(player).isEquipped(ItemRegistry.ANCIENT_WISDOM.get());
    if (!free && XpUtil.getTotalXp(player.experienceLevel, player.experienceProgress) < cost)
      return ActionOutcome.NOT_ENOUGH_XP;
    if (!AbilityState.trySpell(player, Spells.cooldown(player, spell)))
      return ActionOutcome.COOLDOWN;
    float damage = (float) Spells.damage(player, spell);
    switch (spell) {
      case FIRE -> {
        FireSpell.fireEntitiesAround(player, damage);
      }
      case FROSTY -> {
        FrostySpell.freezeEntitiesAround(player, damage);
      }
      case NATURE -> {
        NatureSpell.poisonEntitiesAround(player, damage);
      }
    }
    ServerSpellEffects.send(player, spell);
    if (!free) player.giveExperiencePoints(-cost);
    float volume =
        switch (spell) {
          case FIRE -> 1f;
          case FROSTY -> .93f;
          case NATURE -> .9f;
        };
    float pitch =
        switch (spell) {
          case FIRE -> .66f;
          case FROSTY -> .8f;
          case NATURE -> .93f;
        };
    player
        .level()
        .playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.BLAZE_SHOOT,
            SoundSource.PLAYERS,
            volume,
            pitch);
    return ActionOutcome.ACCEPTED;
  }
}
