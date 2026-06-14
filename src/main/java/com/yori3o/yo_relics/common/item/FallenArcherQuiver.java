package com.yori3o.yo_relics.common.item;


import com.yori3o.yo_relics.impl.PlatformUtil;
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.ItemRegistry;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.puffish.attributesmod.api.PuffishAttributes;
import net.minecraft.world.item.Item;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.TrinketSlotAccess;

import java.util.function.Consumer;
import java.util.function.BiConsumer;



public class FallenArcherQuiver extends Item implements TrinketCallback {

    public FallenArcherQuiver(Item.Properties settings) {
        super(settings);
    }
    
    @Override
    public boolean canEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        TrinketAttachment component = TrinketsApi.getAttachment(entity);
        if (component == null) return true;

        for (Tuple<TrinketSlotAccess,ItemStack> a : component.getEquipped(stack.getItem())) {
            if (!a.getA().equals(slot)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
        return true;
    }

    @Override
    public void forEachTrinketModifier(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier id,
                                       BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        if (PlatformUtil.isModLoaded("puffish_attributes")) {
            boolean isHardMode = false;
            TrinketAttachment component = TrinketsApi.getAttachment(entity);
            if (component != null) isHardMode = component.isEquipped(ItemRegistry.CRIMSON_COVENANT_RING);

            if (isHardMode) {
                 consumer.accept(
                    PuffishAttributes.RANGED_DAMAGE,
                    new AttributeModifier(id.withSuffix("yo_relics/ranged_damage_fallen_archer_quiver"), CommonConfig.HANDLER.instance().fallenArcherQuiverDamageBonus * 1.5f, Operation.ADD_MULTIPLIED_TOTAL)
                );
                 consumer.accept(
                    PuffishAttributes.STEALTH,
                    new AttributeModifier(id.withSuffix("yo_relics/stealth_fallen_archer_quiver"), CommonConfig.HANDLER.instance().fallenArcherQuiverStealthBonus, Operation.ADD_MULTIPLIED_TOTAL)
                );
            } else {
                consumer.accept(
                    PuffishAttributes.RANGED_DAMAGE,
                    new AttributeModifier(id.withSuffix("yo_relics/ranged_damage_fallen_archer_quiver"), CommonConfig.HANDLER.instance().fallenArcherQuiverDamageBonus, Operation.ADD_MULTIPLIED_TOTAL)
                ); 
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.yo_relics.fallen_archer_quiver.desc", String.valueOf(Math.round(CommonConfig.HANDLER.instance().fallenArcherQuiverSaveArrowChance * 100)) + "%").withColor(0xAAAAAA));
        if (!PlatformUtil.isModLoaded("puffish_attributes")) {
            consumer.accept(Component.translatable("item.yo_relics.fallen_archer_quiver.desc_pa_suggest").withColor(0xAAAAAA));
        }
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
	}
}