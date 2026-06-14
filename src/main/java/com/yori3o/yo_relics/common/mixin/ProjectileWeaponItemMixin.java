package com.yori3o.yo_relics.common.mixin;


import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.ItemRegistry;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketsApi;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;



@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemMixin {

    @ModifyVariable(
        method = "useAmmo",
        at = @At(value = "STORE"),
        ordinal = 0
    )
    private static int yo_relics$arrowSaveChance(
            int original,
            ItemStack weapon,
            ItemStack ammo,
            LivingEntity entity,
            boolean creative
    ) {
        
        if (original == 0) return 0;

        if (!(entity instanceof Player player)) return original;

        if (!(weapon.getItem() instanceof BowItem)) return original;
        
        TrinketAttachment tc = TrinketsApi.getAttachment(player);
        if (!tc.isEquipped(ItemRegistry.FALLEN_ARCHER_QUIVER)) return original;

        if (player.getRandom().nextFloat() < (CommonConfig.HANDLER.instance().fallenArcherQuiverSaveArrowChance)) {
            return 0;
        }

        return original;
    }
}
