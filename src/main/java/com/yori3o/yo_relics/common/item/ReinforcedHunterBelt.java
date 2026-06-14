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
import net.minecraft.world.item.Item;
import eu.pb4.trinkets.api.SlotAttributes;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.TrinketAttachment;

import java.util.function.BiConsumer;
import java.util.function.Consumer;



public class ReinforcedHunterBelt extends Item implements TrinketCallback {

    private final Holder<Attribute> amuletSlotModifier;

    public ReinforcedHunterBelt(Item.Properties settings) {
        super(settings);
        this.amuletSlotModifier = SlotAttributes.createAttributeForSlot("other/amulet");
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
            new AttributeModifier(id.withSuffix("yo_relics/armor_reinforced_hunter_belt"), CommonConfig.HANDLER.instance().reinforcedHunterBeltArmorBonus, Operation.ADD_VALUE)
        );
        consumer.accept(
            this.amuletSlotModifier, 
            new AttributeModifier(id.withSuffix("yo_relics/amulet_slot_reinforced_hunter_belt"), CommonConfig.HANDLER.instance().reinforcedHunterBeltAmuletSlotBonus, AttributeModifier.Operation.ADD_VALUE)
        );
    }


    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.yo_relics.reinforced_hunter_belt.desc", String.valueOf(CommonConfig.HANDLER.instance().reinforcedHunterBeltLootingChanceBonus) + "%").withColor(0xAAAAAA));
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_CHAIN;
	}
}