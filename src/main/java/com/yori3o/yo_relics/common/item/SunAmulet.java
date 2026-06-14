package com.yori3o.yo_relics.common.item;


import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.AttributeRegistry;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.TrinketSlotAccess;

import java.util.function.Consumer;
import java.util.function.BiConsumer;



public class SunAmulet extends Item implements TrinketCallback {

    public SunAmulet(Item.Properties settings) {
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
        boolean isHardMode = false;
        TrinketAttachment component = TrinketsApi.getAttachment(entity);
        if (component != null) isHardMode = component.isEquipped(ItemRegistry.CRIMSON_COVENANT_RING);

        if (isHardMode) {
             consumer.accept(
                AttributeRegistry.NATURE_SPELL_DAMAGE,
                new AttributeModifier(id.withSuffix("yo_relics/nature_spell_damage_sun_amulet"), CommonConfig.HANDLER.instance().sunAmuletNatureSpellDamageBonus, Operation.ADD_MULTIPLIED_TOTAL)
            );
        }

         

    }


    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.yo_relics.sun_amulet.desc").withColor(0xAAAAAA));
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        Level world = entity.level();

        if (!world.isClientSide()) {
            if (entity.tickCount % 100 == 0) {           
                if (world.dimensionTypeRegistration().is(Identifier.withDefaultNamespace("overworld"))) {
                    if (world.getOverworldClockTime() > 0 && world.getOverworldClockTime() < 12000) {
                        if (world.canSeeSky(entity.blockPosition()) 
                                && !world.isRaining()
                                && entity.getDeltaMovement().lengthSqr() < 0.01
                                && entity.getHealth() < entity.getMaxHealth()) {

                            entity.heal(1);
                        }
                    }
                }
            }
        }
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
	}
}