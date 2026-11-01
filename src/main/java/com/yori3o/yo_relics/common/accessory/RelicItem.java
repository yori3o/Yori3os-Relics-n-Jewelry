package com.yori3o.yo_relics.common.accessory;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;

public class RelicItem extends Item implements AccessoryBehavior {
    public RelicItem(Properties properties) { super(properties); }

    //? if fabric && <26.1 {
    /*@Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (dev.emi.trinkets.api.TrinketItem.equipItem(player, stack)) return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        return super.use(level, player, hand);
    }
    *///? }

    @Override
    public void tick(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
        ManagedRelicModifiers.update(stack, slot, entity, this);
        DynamicRelicModifiers.update(entity, this);
    }

    @Override
    public void onUnequip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
        ManagedRelicModifiers.clear(entity, this);
        DynamicRelicModifiers.clear(entity, this);
    }

    public void collectAttributeModifiers(ItemStack stack, AccessorySlot slot, LivingEntity entity, Identifier id, BiConsumer<Holder<Attribute>, AttributeModifier> out) {}

    public void appendRelicTooltip(ItemStack stack, TooltipContext context, Consumer<Component> out, TooltipFlag flag) {}

    //? if >=26.1 {
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        appendRelicTooltip(stack, context, out, flag);
        com.yori3o.yo_relics.common.client.RelicTooltips.append(this, stack, out);
    }
    //? } else {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> out, TooltipFlag flag) {
        appendRelicTooltip(stack, context, out::add, flag);
        com.yori3o.yo_relics.common.client.RelicTooltips.append(this, stack, out::add);
    }
    *///? }

    @Override
    public boolean canEquip(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
        return Equipment.of(entity).equipped(stack.getItem(), false).stream().allMatch(slot::equals);
    }
}
