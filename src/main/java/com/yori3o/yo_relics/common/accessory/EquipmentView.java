package com.yori3o.yo_relics.common.accessory;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface EquipmentView {
  List<AccessorySlot> equipped(Item item, boolean cosmetic);

  /** Functional, active accessories only. Cosmetic stacks never grant abilities. */
  List<ItemStack> stacks();

  default boolean isEquipped(Item item) {
    return !equipped(item, false).isEmpty();
  }
}
