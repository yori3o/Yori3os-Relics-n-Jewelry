package com.yori3o.yo_relics.common.mixin;

import com.yori3o.yo_relics.common.accessory.Equipment;
import com.yori3o.yo_relics.common.accessory.EquipmentView;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemMixin {

  @ModifyVariable(method = "useAmmo", at = @At(value = "STORE"), ordinal = 0)
  private static int yo_relics$arrowSaveChance(
      int original, ItemStack weapon, ItemStack ammo, LivingEntity entity, boolean creative) {

    if (original == 0) return 0;

    if (!(entity instanceof Player player)) return original;

    if (!(weapon.getItem() instanceof BowItem)) return original;

    EquipmentView tc = Equipment.of(player);
    if (!tc.isEquipped(ItemRegistry.FALLEN_ARCHER_QUIVER.get())) return original;

    if (player.getRandom().nextFloat()
        < (com.yori3o.yo_relics.common.config.GameRules.forLevel(player.level())
            .fallenArcherQuiverSaveArrowChance)) {
      return 0;
    }

    return original;
  }
}
