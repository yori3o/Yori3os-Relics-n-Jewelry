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
public final class EquipmentPlatform {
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
                @Override public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) { return behavior.getEquipSound(stack, new AccessorySlot(slot), entity); }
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
//? } else if fabric {
/*package com.yori3o.yo_relics.impl;
import com.yori3o.yo_relics.common.accessory.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.sounds.SoundEvent;
import java.util.*;
import java.util.function.BiConsumer;
import dev.emi.trinkets.api.*;
import com.google.common.collect.*;
public final class EquipmentPlatform {
    public static EquipmentView view(LivingEntity entity) {
        return new EquipmentView() {
          @Override public List<AccessorySlot> equipped(Item item, boolean cosmetic) {
            return entity == null ? List.of() : TrinketsApi.getTrinketComponent(entity)
            .map(component -> component.getEquipped(item).stream().map(pair -> new AccessorySlot(pair.getA())).toList()).orElse(List.of());
          }
          @Override public List<ItemStack> stacks() {
            return entity == null ? List.of() : TrinketsApi.getTrinketComponent(entity)
                .map(component -> component.getAllEquipped().stream().map(pair -> pair.getB()).toList()).orElse(List.of());
          }
        };
    }
    public static void refreshSlotModifiers(LivingEntity entity) {
        TrinketsApi.getTrinketComponent(entity).ifPresent(component -> {
            for (var equipped : component.getAllEquipped()) {
                if (!(equipped.getB().getItem() instanceof AccessoryBehavior behavior)) continue;
                behavior.forEachSlotModifier(entity, SlotAttributes.getIdentifier(equipped.getA()), (target, modifier) -> {
                    var names = target.split("/", 2);
                    var group = component.getInventory().get(names[0]);
                    var inventory = group == null ? null : group.get(names[1]);
                    if (inventory != null && !modifier.equals(inventory.getModifiers().get(modifier.id()))) {
                        inventory.removeModifier(modifier.id());
                        inventory.addModifier(modifier);
                    }
                });
            }
        });
    }
    public static void register() {
        for (var item : BuiltInRegistries.ITEM) if (item instanceof AccessoryBehavior behavior) {
            TrinketsApi.registerTrinket(item, new Trinket() {
                @Override public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) { behavior.tick(stack, new AccessorySlot(slot), entity); }
                @Override public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) { behavior.onEquip(stack, new AccessorySlot(slot), entity); }
                @Override public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) { behavior.onUnequip(stack, new AccessorySlot(slot), entity); }
                @Override public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) { return behavior.canEquip(stack, new AccessorySlot(slot), entity); }
                @Override public boolean canUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) { return behavior.canUnequip(stack, new AccessorySlot(slot), entity); }
                @Override public Holder<SoundEvent> getEquipSound(ItemStack stack, SlotReference slot, LivingEntity entity) { return behavior.getEquipSound(stack, new AccessorySlot(slot), entity); }
                @Override public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) { return behavior.canEquipFromUse(stack, entity); }
                @Override public TrinketEnums.DropRule getDropRule(ItemStack stack, SlotReference slot, LivingEntity entity) { return behavior.getDropRule(stack, new AccessorySlot(slot), entity) == DropRule.KEEP ? TrinketEnums.DropRule.KEEP : TrinketEnums.DropRule.DEFAULT; }
                @Override public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, ResourceLocation id) {
                    Multimap<Holder<Attribute>, AttributeModifier> out = HashMultimap.create();
                    behavior.forEachTrinketModifier(stack, new AccessorySlot(slot), entity, id, out::put);
                    behavior.forEachSlotModifier(entity, id, (name, modifier) -> SlotAttributes.addSlotModifier(out, name, modifier.id(), modifier.amount(), modifier.operation()));
                    return out;
                }
            });
        }
    }
}

*///? } else {
/*package com.yori3o.yo_relics.impl;
import com.yori3o.yo_relics.common.accessory.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.sounds.SoundEvent;
import java.util.*;
import java.util.function.BiConsumer;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.*;
import com.google.common.collect.*;
public final class EquipmentPlatform {
    private static AccessorySlot slot(SlotContext slot) { return new AccessorySlot(slot.identifier() + "/" + slot.index()); }
    public static EquipmentView view(LivingEntity entity) {
        return new EquipmentView() {
          @Override public List<AccessorySlot> equipped(Item item, boolean cosmetic) {
            return entity == null ? List.of() : CuriosApi.getCuriosInventory(entity)
            // The Item overload caches results for a tick, including queries during inventory loading.
            .map(handler -> handler.findCurios(stack -> stack.getItem() == item).stream().map(result -> slot(result.slotContext())).toList()).orElse(List.of());
          }
          @Override public List<ItemStack> stacks() {
            var stacks = new ArrayList<ItemStack>();
            if (entity != null) CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
                for (var inventory : handler.getCurios().values()) {
                    var functional = inventory.getStacks();
                    var active = inventory.getActiveStates();
                    for (int index = 0; index < functional.getSlots(); index++) {
                        if (index < active.size() && !active.get(index)) continue;
                        var stack = functional.getStackInSlot(index);
                        if (!stack.isEmpty()) stacks.add(stack);
                    }
                }
            });
            return List.copyOf(stacks);
          }
        };
    }
    public static void refreshSlotModifiers(LivingEntity entity) {
        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            var probe = ResourceLocation.fromNamespaceAndPath("yo_relics", "probe/");
            for (var source : handler.getCurios().values()) {
                var stacks = source.getStacks();
                for (int index = 0; index < stacks.getSlots(); index++) {
                    if (!(stacks.getStackInSlot(index).getItem() instanceof AccessoryBehavior behavior)) continue;
                    behavior.forEachSlotModifier(entity, probe, (target, requested) -> {
                        var inventory = handler.getStacksHandler(target.substring(target.indexOf('/') + 1)).orElse(null);
                        if (inventory == null) return;
                        // Curios supplies its own slot ID to getAttributeModifiers. Preserve that existing ID.
                        var suffix = requested.id().getPath().substring(probe.getPath().length());
                        for (var old : List.copyOf(inventory.getModifiers().values())) {
                            if (!old.id().getPath().endsWith(suffix)) continue;
                            var replacement = new AttributeModifier(old.id(), requested.amount(), requested.operation());
                            if (!replacement.equals(old)) {
                                inventory.removeModifier(old.id()); inventory.addTransientModifier(replacement);
                            }
                        }
                    });
                }
            }
        });
    }
    public static void register() {
        for (var item : BuiltInRegistries.ITEM) if (item instanceof AccessoryBehavior behavior) {
            CuriosApi.registerCurio(item, new ICurioItem() {
                @Override public void curioTick(SlotContext slot, ItemStack stack) { if (!slot.cosmetic()) behavior.tick(stack, slot(slot), slot.entity()); }
                @Override public void onEquip(SlotContext slot, ItemStack previous, ItemStack stack) { if (!slot.cosmetic()) behavior.onEquip(stack, slot(slot), slot.entity()); }
                @Override public void onUnequip(SlotContext slot, ItemStack next, ItemStack stack) { if (!slot.cosmetic()) behavior.onUnequip(stack, slot(slot), slot.entity()); }
                @Override public boolean canEquip(SlotContext slot, ItemStack stack) { return behavior.canEquip(stack, slot(slot), slot.entity()); }
                @Override public boolean canUnequip(SlotContext slot, ItemStack stack) { return behavior.canUnequip(stack, slot(slot), slot.entity()); }
                @Override public boolean canEquipFromUse(SlotContext slot, ItemStack stack) { return behavior.canEquipFromUse(stack, slot.entity()); }
                @Override public ICurio.SoundInfo getEquipSound(SlotContext slot, ItemStack stack) { return new ICurio.SoundInfo(behavior.getEquipSound(stack, slot(slot), slot.entity()).value(), 1, 1); }
                @Override public ICurio.DropRule getDropRule(SlotContext slot, net.minecraft.world.damagesource.DamageSource source, boolean recentlyHit, ItemStack stack) { return getDropRule(slot, source, 0, recentlyHit, stack); }
                // Curios 9.5.1's ItemizedCurioCapability calls this legacy overload directly.
                @Override public ICurio.DropRule getDropRule(SlotContext slot, net.minecraft.world.damagesource.DamageSource source, int looting, boolean recentlyHit, ItemStack stack) { return behavior.getDropRule(stack, slot(slot), slot.entity()) == DropRule.KEEP ? ICurio.DropRule.ALWAYS_KEEP : ICurio.DropRule.DEFAULT; }
                @Override public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slot, ResourceLocation id, ItemStack stack) {
                    Multimap<Holder<Attribute>, AttributeModifier> out = HashMultimap.create();
                    if (slot.cosmetic()) return out;
                    behavior.forEachTrinketModifier(stack, slot(slot), slot.entity(), id, out::put);
                    behavior.forEachSlotModifier(slot.entity(), id, (name, modifier) -> CuriosApi.addSlotModifier(out, name.substring(name.indexOf('/') + 1), modifier.id(), modifier.amount(), modifier.operation()));
                    return out;
                }
            });
        }
    }
}

*///? }
