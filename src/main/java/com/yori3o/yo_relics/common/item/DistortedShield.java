package com.yori3o.yo_relics.common.item;


import com.yori3o.yo_relics.common.YoRelicsClient;
import com.yori3o.yo_relics.common.client.CooldownHandler;
import com.yori3o.yo_relics.common.client.WidgetsHandler;
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.network.ClientSender;
import com.yori3o.yo_relics.common.util.Dash;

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
import net.minecraft.world.entity.ai.attributes.Attributes;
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



public class DistortedShield extends Item implements TrinketCallback {

    public static final float DASH_STRENGTH = 0.72f;
    private static boolean dashKeyWasDown = false;


    public DistortedShield(Item.Properties settings) {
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
            new AttributeModifier(id.withSuffix("yo_relics/armor_distorted_shield"), CommonConfig.HANDLER.instance().distortedShieldArmorBonus, Operation.ADD_VALUE)
        );
    }



    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.yo_relics.distorted_shield.desc", YoRelicsClient.DASH.getTranslatedKeyMessage(), CommonConfig.HANDLER.instance().dashDistortedShieldCooldown).withColor(0xAAAAAA));
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        Level world = entity.level();

        if (world.isClientSide()) {     
            boolean down = YoRelicsClient.DASH.isDown();

            if (down && !dashKeyWasDown) {
                long lastUse = CooldownHandler.dashCooldown;
                if (world.getGameTime() - lastUse >= CooldownHandler.dashLastCooldown) {

                    if (Dash.applyDashImpulse(entity, DASH_STRENGTH)) {

                        WidgetsHandler.setActiveDashWidget(true);

                        CooldownHandler.dashLastCooldown = CommonConfig.HANDLER.instance().dashDistortedShieldCooldown * 20;
                        CooldownHandler.dashCooldown = world.getGameTime();
                        ClientSender.dash();
                    }
                }
            }

            dashKeyWasDown = down;      
        }
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_NETHERITE;
	}
}