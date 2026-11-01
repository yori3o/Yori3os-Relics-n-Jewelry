package com.yori3o.yo_relics.common.client;

import com.yori3o.yo_relics.common.config.GameRules;
import com.yori3o.yo_relics.common.network.*;
import java.util.EnumMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;

/** At most one pending prediction per ability; late replies cannot undo a newer player/session. */
public final class ClientPredictions {
  private record Pending(int id, SoundInstance sound) {}

  private static final EnumMap<AbilityKind, Pending> PENDING = new EnumMap<>(AbilityKind.class);
  private static int sequence;

  private ClientPredictions() {}

  public static boolean pending(AbilityKind kind) {
    return PENDING.containsKey(kind);
  }

  public static int begin(AbilityKind kind, SoundInstance sound) {
    if (pending(kind))
      throw new IllegalStateException("An ability is already awaiting its server reply");
    sequence = sequence == Integer.MAX_VALUE ? 1 : sequence + 1;
    PENDING.put(kind, new Pending(sequence, sound));
    return sequence;
  }

  public static void result(ActionResultPayload result) {
    var pending = PENDING.get(result.ability());
    if (pending == null || pending.id() != result.requestId()) return;
    PENDING.remove(result.ability());
    if (result.outcome() != ActionOutcome.ACCEPTED && pending.sound() != null)
      Minecraft.getInstance().getSoundManager().stop(pending.sound());
    state(result.state(), false);
    if (result.outcome() == ActionOutcome.NOT_ENOUGH_XP) ClientAbilities.notEnoughXp();
  }

  public static void state(AbilitySnapshot state, boolean resetPredictions) {
    if (resetPredictions) {
      clear();
      SpellMenu.cancel();
      CooldownHandler.resetAbilities();
    }
    // Periodic authoritative snapshots also acknowledge processed requests, so a prediction cannot
    // get stuck.
    for (var it = PENDING.entrySet().iterator(); it.hasNext(); ) {
      var entry = it.next();
      if (entry.getValue().id() <= state.processedRequest()) {
        if (entry.getKey() == AbilityKind.RAGE
            && !state.usingRage()
            && entry.getValue().sound() != null)
          Minecraft.getInstance().getSoundManager().stop(entry.getValue().sound());
        it.remove();
      }
    }
    if (RageHandler.rageActive != state.rageAvailable())
      com.yori3o.yo_relics.common.event.ClientEvents.syncHardMode(state.rageAvailable());
    if (!pending(AbilityKind.DASH))
      CooldownHandler.setDash(state.dashRemaining(), state.dashDuration());
    if (!pending(AbilityKind.SPELL))
      CooldownHandler.setSpell(state.spellRemaining(), state.spellDuration());
    if (!pending(AbilityKind.RAGE)) {
      RageHandler.ragePoints =
          Float.isFinite(state.rage())
              ? Math.clamp(state.rage(), 0, GameRules.client().rageMaximum)
              : 0;
      RageHandler.usingRage = state.usingRage();
      RageHandler.updateBarFillAmount();
    }
  }

  public static void clear() {
    for (var pending : PENDING.values())
      if (pending.sound() != null) Minecraft.getInstance().getSoundManager().stop(pending.sound());
    PENDING.clear();
  }
}
