package com.yori3o.yo_relics.common.item;


import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.network.ServerSender;
import com.yori3o.yo_relics.common.server.RageServerHandler;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;

import eu.pb4.trinkets.api.SlotAttributes;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketDropRule;
import eu.pb4.trinkets.api.TrinketSlotAccess;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.BiConsumer;



public class CrimsonCovenantRing extends Item implements TrinketCallback {

    private final Holder<Attribute> amuletSlotModifier;

    public CrimsonCovenantRing(Item.Properties settings) {
        super(settings);
        this.amuletSlotModifier = SlotAttributes.createAttributeForSlot("other/amulet");
    }

    @Override
    public void onEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity instanceof Player player) {
            ServerSender.sendHardModeToPlayer(player, true);
        }
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
        return true;
    }
  
    @Override
    public void onUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity instanceof Player player) {
            ServerSender.sendHardModeToPlayer(player, false);
        }
        UUID uuid = entity.getUUID();
        
        int durationLeft = RageServerHandler.ragesLeft.getOrDefault(uuid, -1);

        if (durationLeft != -1) {
            RageServerHandler.ragesLeft.remove(uuid);
            RageServerHandler.stopRageForPlayer((Player)entity);  
        }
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
    public boolean canUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (((Player)entity).isCreative()) return true;
        return false;
    }

    @Override
    public void forEachTrinketModifier(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier id,
                                       BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
            this.amuletSlotModifier, 
            new AttributeModifier(id.withSuffix("yo_relics/amulet_slot_crimson_covenant_ring"), 1, AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        if (!Minecraft.getInstance().hasShiftDown()) {    
            consumer.accept(Component.translatable("item.yo_relics.crimson_covenant_ring.desc_lore").withColor(0xFFAA00));
            consumer.accept(Component.translatable("item.yo_relics.crimson_covenant_ring.desc_lore_2").withColor(0xFFAA00));
            consumer.accept(Component.translatable("item.yo_relics.crimson_covenant_ring.desc_press_shift").withColor(0xAAAAAA));
        } else {
            consumer.accept(Component.translatable("item.yo_relics.crimson_covenant_ring.desc_1").withColor(0xAAAAAA));
            consumer.accept(Component.translatable("item.yo_relics.crimson_covenant_ring.desc_2").withColor(0xAAAAAA));
            consumer.accept(Component.translatable("item.yo_relics.crimson_covenant_ring.desc_3", String.valueOf(Math.round((CommonConfig.HANDLER.instance().crimsonCovenantRingDamageMultiplier - 1) * 100)) + "%").withColor(0xAAAAAA));
            consumer.accept(Component.translatable("item.yo_relics.crimson_covenant_ring.desc_4", String.valueOf(-CommonConfig.HANDLER.instance().crimsonCovenantRingHealthReduction)).withColor(0xAAAAAA));
            consumer.accept(Component.translatable("item.yo_relics.crimson_covenant_ring.desc_5").withColor(0xAA0000));
        }
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_NETHERITE;
	}

    @Override
    public TrinketDropRule getDropRule(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return TrinketDropRule.KEEP;
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {

        if (!entity.level().isClientSide()) {
            
            UUID uuid = entity.getUUID();
            
            int durationLeft = RageServerHandler.ragesLeft.getOrDefault(uuid, -1);

            if (durationLeft != -1) {
                if (durationLeft > 0) {
                    durationLeft--;
                    RageServerHandler.ragesLeft.replace(uuid, durationLeft);
                } else {
                    RageServerHandler.ragesLeft.remove(uuid);
                    RageServerHandler.stopRageForPlayer((Player)entity);
                }
            }
        }
    }

}