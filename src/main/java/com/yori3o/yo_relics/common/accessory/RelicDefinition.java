package com.yori3o.yo_relics.common.accessory;

import com.yori3o.yo_relics.common.config.GameRules;
import java.util.List;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.*;

/**
 * Immutable descriptions for accessories whose behavior consists of configured attribute bonuses.
 */
public record RelicDefinition(Holder<SoundEvent> sound, String tooltipKey, List<Bonus> bonuses) {
  public RelicDefinition {
    bonuses = List.copyOf(bonuses);
  }

  public record Bonus(
      String idSuffix,
      Holder<Attribute> attribute,
      ToDoubleFunction<GameRules.Snapshot> value,
      AttributeModifier.Operation operation) {}
}
