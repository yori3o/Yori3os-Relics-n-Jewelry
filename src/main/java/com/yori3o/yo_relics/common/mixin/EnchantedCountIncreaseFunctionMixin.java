package com.yori3o.yo_relics.common.mixin;


 
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.ItemRegistry;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketsApi;

import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;



@Mixin(EnchantedCountIncreaseFunction.class)
public class EnchantedCountIncreaseFunctionMixin {

    @Shadow
    @Final
    private Holder<Enchantment> enchantment;

    @ModifyExpressionValue(
        method = "run",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I"
        )
    )
    private int addLootingLevel(int originalLevel, ItemStack itemStack, LootContext lootContext) {

        Entity entity = lootContext.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);

        if (this.enchantment.is(Enchantments.LOOTING) && entity instanceof Player player) {

            TrinketAttachment tc = TrinketsApi.getAttachment(player);
            
            if (tc.isEquipped(ItemRegistry.HUNTER_BELT)) {
                if (Math.random() < (CommonConfig.HANDLER.instance().hunterBeltLootingChanceBonus / 100f)) originalLevel += 1;
            } else if (tc.isEquipped(ItemRegistry.REINFORCED_HUNTER_BELT)) {
                if (Math.random() < (CommonConfig.HANDLER.instance().reinforcedHunterBeltLootingChanceBonus / 100f)) originalLevel += 2;
            }
        }

        return originalLevel;
    }
}
