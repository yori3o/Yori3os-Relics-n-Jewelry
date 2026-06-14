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

import java.util.function.BiConsumer;
import java.util.function.Consumer;



public class CelestialAegis extends Item implements TrinketCallback {

    public static final float DASH_STRENGTH = 0.9f;
    private static boolean dashKeyWasDown = false;


    public CelestialAegis(Item.Properties settings) {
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
            Attributes.KNOCKBACK_RESISTANCE,
            new AttributeModifier(id.withSuffix("yo_relics/knockback_resistance_celestial_aegis"), CommonConfig.HANDLER.instance().celestialAegisKnockbackResistanceBonus, Operation.ADD_VALUE)
        );
        consumer.accept(
            Attributes.ARMOR,
            new AttributeModifier(id.withSuffix("yo_relics/armor_celestial_aegis"), CommonConfig.HANDLER.instance().celestialAegisArmorBonus, Operation.ADD_VALUE)
        );
        consumer.accept(
            Attributes.MAX_HEALTH,
            new AttributeModifier(id.withSuffix("yo_relics/max_health_celestial_aegis"), CommonConfig.HANDLER.instance().celestialAegisHealthBonus, Operation.ADD_VALUE)
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.yo_relics.celestial_aegis.desc", YoRelicsClient.DASH.getTranslatedKeyMessage(), CommonConfig.HANDLER.instance().dashCelestialAegisCooldown).withColor(0xAAAAAA));
        consumer.accept(Component.translatable("item.yo_relics.celestial_aegis.desc_2").withColor(0xAAAAAA));
        consumer.accept(Component.translatable("item.yo_relics.celestial_aegis.desc_3").withColor(0xAAAAAA));
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {

        Level world = entity.level();

        if (world.isClientSide()) {     
            boolean down = YoRelicsClient.DASH.isDown();
            if (down && !dashKeyWasDown) {
                long lastUse = CooldownHandler.dashCooldown;
                if (world.getGameTime() - lastUse >= CommonConfig.HANDLER.instance().dashCelestialAegisCooldown * 20) {

                    if (Dash.applyDashImpulse(entity, DASH_STRENGTH)) {
                        WidgetsHandler.setActiveDashWidget(true);

                        CooldownHandler.dashLastCooldown = CommonConfig.HANDLER.instance().dashCelestialAegisCooldown * 20;
                        CooldownHandler.dashCooldown = world.getGameTime();
                        ClientSender.dash();
                    }
                }
            }

            dashKeyWasDown = down;      
        } else {
            if (entity.getTicksFrozen() > 0) {           
                entity.setTicksFrozen(0);
            }
            if (entity.hurtMarked) {
                entity.hurtMarked = false;
            }
        }
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_NETHERITE;
	}

}