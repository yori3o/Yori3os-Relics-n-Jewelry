package com.yori3o.yo_relics.common.item;


import com.yori3o.yo_relics.common.config.CommonConfig;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;

import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketSlotAccess;

import java.util.function.Consumer;
import java.util.function.BiConsumer;



public class FrostyShield extends Item implements TrinketCallback {

    public FrostyShield(Item.Properties settings) {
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
         consumer.accept(
            Attributes.ARMOR,
            new AttributeModifier(id.withSuffix("yo_relics/armor_frosty_shield"), CommonConfig.HANDLER.instance().frostyShieldArmorBonus, Operation.ADD_VALUE)
        );
         consumer.accept(
            Attributes.KNOCKBACK_RESISTANCE,
            new AttributeModifier(id.withSuffix("yo_relics/knockback_resistance_frosty_shield"), CommonConfig.HANDLER.instance().frostyShieldKnockbackResistanceBonus, Operation.ADD_VALUE)
        );
         consumer.accept(
            Attributes.MOVEMENT_SPEED,
            new AttributeModifier(id.withSuffix("yo_relics/movement_speed_frosty_shield"), CommonConfig.HANDLER.instance().frostyShieldSpeedBonus, Operation.ADD_MULTIPLIED_TOTAL)
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.yo_relics.frosty_shield.desc").withColor(0xAAAAAA));
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {

        Level world = entity.level();

        if (!world.isClientSide()) {
            if (entity.getTicksFrozen() > 0) {           
                entity.setTicksFrozen(0);
            }
        }
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_NETHERITE;
	}

}