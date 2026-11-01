package com.yori3o.yo_relics.common.server;

import com.yori3o.yo_relics.common.accessory.Equipment;
import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.network.ActionOutcome;
import com.yori3o.yo_relics.common.sound.SoundRegistry;
import com.yori3o.yo_relics.common.spell.SpellId;
import com.yori3o.yo_relics.common.util.AbilityRules;
import com.yori3o.yo_relics.common.util.Dash;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

/** Authoritative action handling, independently of packet registration and client prediction. */
public final class AbilityActions {
  private AbilityActions() {}

  public static ActionOutcome dash(
      ServerPlayer player, int requestId, float forward, float strafe) {
    if (!AbilityState.acceptRequest(player, requestId)
        || !AbilityRules.validDashInput(forward, strafe)) return ActionOutcome.INVALID_REQUEST;
    if (!player.isAlive() || player.isSpectator()) return ActionOutcome.NOT_ALIVE;
    var equipment = Equipment.of(player);
    boolean aegis = equipment.isEquipped(ItemRegistry.CELESTIAL_AEGIS.get());
    if (!aegis && !equipment.isEquipped(ItemRegistry.DISTORTED_SHIELD.get()))
      return ActionOutcome.NOT_EQUIPPED;
    if (!AbilityState.tryDash(player)) return ActionOutcome.COOLDOWN;
    var rules = GameRules.server();
    Dash.applyDashImpulse(
        player, aegis ? rules.aegisDashStrength : rules.dashStrength, forward, strafe);
    // Approval keeps the existing client prediction. A full motion packet here would overwrite
    // jumping/falling Y.
    player.causeFoodExhaustion(rules.dashExhaustion);
    player
        .level()
        .playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundRegistry.DASH,
            SoundSource.PLAYERS,
            .66f,
            1f);
    return ActionOutcome.ACCEPTED;
  }

  public static ActionOutcome rage(ServerPlayer player, int requestId) {
    if (!AbilityState.acceptRequest(player, requestId)) return ActionOutcome.INVALID_REQUEST;
    return AbilityState.tryRage(player) ? ActionOutcome.ACCEPTED : ActionOutcome.NOT_READY;
  }

  public static ActionOutcome cast(ServerPlayer player, int requestId, SpellId spell) {
    if (!AbilityState.acceptRequest(player, requestId)) return ActionOutcome.INVALID_REQUEST;
    return SpellHandler.spellCast(spell, player);
  }
}
