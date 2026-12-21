//? if >=26.1 {
package com.yori3o.yo_relics.impl;
import com.yori3o.yo_relics.common.accessory.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.sounds.SoundEvent;
import java.util.*;
import java.util.function.BiConsumer;
import eu.pb4.trinkets.api.*;
import eu.pb4.trinkets.api.callback.TrinketCallback;
public final class ModernTrinkets {
    private static final Map<String, Holder<Attribute>> SLOT_ATTRIBUTES = new HashMap<>();

    /** Must run while the attribute registry is writable, on both client and server. */
    public static void registerSlotAttributes() {
        SLOT_ATTRIBUTES.computeIfAbsent("other/amulet", SlotAttributes::createAttributeForSlot);
    }

    private static Holder<Attribute> slotAttribute(String name) {
        var attribute = SLOT_ATTRIBUTES.get(name);
        if (attribute == null) throw new IllegalStateException("Slot attribute was not registered during mod initialization: " + name);
        return attribute;
    }

    public static EquipmentView view(LivingEntity entity) {
        return new EquipmentView() {
          @Override public List<AccessorySlot> equipped(Item item, boolean cosmetic) {
            var attachment = entity == null ? null : TrinketsApi.getAttachment(entity);
            if (attachment == null) return List.of();
            var slots = new ArrayList<AccessorySlot>();
            for (var slot : attachment.equipped(item, cosmetic)) slots.add(new AccessorySlot(slot));
            return slots;
          }
          @Override public List<ItemStack> stacks() {
            var attachment = entity == null ? null : TrinketsApi.getAttachment(entity);
            if (attachment == null) return List.of();
            var stacks = new ArrayList<ItemStack>();
            attachment.forEach((slot, stack) -> {
                //? if fabric || >=26.2 {
                if (slot.cosmetic()) return;
                //? }
                if (!stack.isEmpty() && slot.canApplyEffects()) stacks.add(stack);
            });
            return List.copyOf(stacks);
          }
        };
    }
    /** Re-evaluate configured slot counts when the integrated host applies settings. */
    public static void refreshSlotModifiers(LivingEntity entity) {
        var attachment = TrinketsApi.getAttachment(entity);
        if (attachment == null) return;
        attachment.forEach((slot, stack) -> {
            //? if fabric || >=26.2 {
            if (slot.cosmetic()) return;
            //? }
            if (!slot.canApplyEffects() || !(stack.getItem() instanceof AccessoryBehavior behavior)) return;
            behavior.forEachSlotModifier(entity, SlotAttributes.getIdentifier(slot), (target, modifier) -> {
                var inventory = attachment.getInventory(target);
                //? if neoforge && <26.2 {
                /*// This pinned beta predates the public slot-modifier API. Keep the implementation dependency here.
                if (inventory instanceof eu.pb4.trinkets.impl.TrinketInventoryImpl impl && !modifier.equals(impl.getModifiers().get(modifier.id()))) {
                    impl.removeModifier(modifier.id());
                    impl.addModifiers(modifier);
                }
                *///? } else {
                if (inventory != null && !modifier.equals(inventory.getSlotCountModifier(modifier.id()))) {
                    inventory.removeSlotCountModifier(modifier.id());
                    inventory.addSlotCountModifier(modifier);
                }
                //? }
            });
        });
    }
    public static void register() {
        //? if fabric {
        registerSlotAttributes();
        //? }
        // Fail at initialization if the loader's registration hook was missed; tooltips never register.
        slotAttribute("other/amulet");
        for (var item : BuiltInRegistries.ITEM) if (item instanceof AccessoryBehavior behavior) {
            TrinketCallback.setCallback(item, new TrinketCallback() {
                @Override public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) { behavior.tick(stack, new AccessorySlot(slot), entity); }
                @Override public void onEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) { behavior.onEquip(stack, new AccessorySlot(slot), entity); }
                @Override public void onUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) { behavior.onUnequip(stack, new AccessorySlot(slot), entity); }
                @Override public boolean canEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) { return behavior.canEquip(stack, new AccessorySlot(slot), entity); }
                @Override public boolean canUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) { return behavior.canUnequip(stack, new AccessorySlot(slot), entity); }
                //? if >=26.4 {
                /*@Override public Optional<Holder<SoundEvent>> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
                    return Optional.ofNullable(behavior.getEquipSound(stack, new AccessorySlot(slot), entity));
                }
                *///? } else {
                @Override public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) { return behavior.getEquipSound(stack, new AccessorySlot(slot), entity); }
                //? }
                @Override public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) { return behavior.canEquipFromUse(stack, entity); }
                @Override public TrinketDropRule getDropRule(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) { return behavior.getDropRule(stack, new AccessorySlot(slot), entity) == DropRule.KEEP ? TrinketDropRule.KEEP : TrinketDropRule.DEFAULT; }
                @Override public void forEachTrinketModifier(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier id, BiConsumer<Holder<Attribute>, AttributeModifier> out) {
                    behavior.forEachTrinketModifier(stack, new AccessorySlot(slot), entity, id, out);
                    behavior.forEachSlotModifier(entity, id, (name, modifier) -> out.accept(slotAttribute(name), modifier));
                }
            });
        }
    }
}
//? }
