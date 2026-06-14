package com.yori3o.yo_relics.common.item;


 
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.network.ServerSender;
import com.yori3o.yo_relics.common.util.PlayerCustomData;

import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Tuple;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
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



public class VoidAmulet extends Item implements TrinketCallback {

    public static final int HEALTH_DECREASE_AFTER_USE = -2;
    public static final Identifier HEALTH_MODIFIER_ID = Identifier.fromNamespaceAndPath("yo_relics", "max_health_void_amulet_decrease");


    public VoidAmulet(Item.Properties settings) {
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
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.yo_relics.void_amulet.desc", (CommonConfig.HANDLER.instance().voidAmuletCooldown / 60)).withColor(0xAAAAAA));
        consumer.accept(Component.translatable("item.yo_relics.void_amulet.desc_2", -CommonConfig.HANDLER.instance().voidAmuletHealthReduction).withColor(0xAAAAAA));
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        Level world = entity.level();
   
        if (!world.isClientSide()) { 
            if (world.dimensionTypeRegistration().is(Identifier.withDefaultNamespace("the_end"))) {
                if (entity.getY() < 0) {
                    long lastUse = ((PlayerCustomData) entity).getVoidAmuletLastUse();
                    if (world.getGameTime() - lastUse >= CommonConfig.HANDLER.instance().voidAmuletCooldown * 20) {

                        AttributeInstance ai = entity.getAttribute(Attributes.MAX_HEALTH);

                        if (ai.getValue() <= 2) return;

                        if (!ai.hasModifier(HEALTH_MODIFIER_ID)) {
                            ai.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, HEALTH_DECREASE_AFTER_USE, Operation.ADD_VALUE));
                        } else {
                            AttributeModifier attribute = ai.getModifier(HEALTH_MODIFIER_ID);
                            double value = attribute.amount() + HEALTH_DECREASE_AFTER_USE;
                            ai.addOrReplacePermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, value, Operation.ADD_VALUE));
                        }

                        ((PlayerCustomData) entity).setVoidAmuletLastUse(world.getGameTime());

                        ServerSender.voidAmuletUse(((Player) entity), world.getGameTime());
                        
                        entity.addEffect(new MobEffectInstance(
                            MobEffects.LEVITATION,
                            300,
                            3,
                            true,
                            true
                        ));
                        entity.addEffect(new MobEffectInstance(
                            MobEffects.SLOW_FALLING,
                            440,
                            0,
                            true,
                            true
                        ));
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