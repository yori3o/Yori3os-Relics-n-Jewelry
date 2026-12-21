//? if >=26.1 {
package com.yori3o.yo_relics.impl;

import com.yori3o.yo_relics.common.accessory.EquipmentView;
import net.minecraft.world.entity.LivingEntity;

/** Select exactly one inventory so wearing an item cannot apply its effects twice. */
public final class EquipmentPlatform {
    //? if neoforge {
    /*private static final boolean CURIOS = !net.neoforged.fml.ModList.get().isLoaded("trinkets_updated");
    *///? }

    public static void registerSlotAttributes() {
        //? if neoforge {
        /*if (CURIOS) return;
        *///? }
        ModernTrinkets.registerSlotAttributes();
    }

    public static void register() {
        //? if neoforge {
        /*if (CURIOS) {
            if (!net.neoforged.fml.ModList.get().isLoaded("curios")) {
                throw new IllegalStateException("Yo Relics requires either Trinkets Updated or Curios API on NeoForge.");
            }
            ModernCurios.register();
            return;
        }
        *///? }
        ModernTrinkets.register();
    }

    public static EquipmentView view(LivingEntity entity) {
        //? if neoforge {
        /*if (CURIOS) return ModernCurios.view(entity);
        *///? }
        return ModernTrinkets.view(entity);
    }

    public static void refreshSlotModifiers(LivingEntity entity) {
        //? if neoforge {
        /*if (CURIOS) {
            ModernCurios.refreshSlotModifiers(entity);
            return;
        }
        *///? }
        ModernTrinkets.refreshSlotModifiers(entity);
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
