package com.yori3o.yo_relics.common.accessory;

import com.yori3o.yo_relics.impl.EquipmentPlatform;
import net.minecraft.world.entity.LivingEntity;

public final class Equipment {
  private Equipment() {}

  /** Always returns a view, including for entities with no equipment inventory. */
  public static EquipmentView of(LivingEntity entity) {
    return EquipmentPlatform.view(entity);
  }
}
