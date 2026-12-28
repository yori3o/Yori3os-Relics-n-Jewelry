//? if neoforge && >=26.1 {
/*package com.yori3o.yo_relics.impl;
import com.yori3o.yo_relics.common.accessory.*;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.sounds.SoundEvent;
import java.util.*;
import java.util.function.BiConsumer;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.*;
import com.google.common.collect.*;
public final class ModernCurios {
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
            var probe = Identifier.fromNamespaceAndPath("yo_relics", "probe/");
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
    // Curios queues stacks from removed slots during datapack sync, before player login.
    // Consume only our orphaned footwear before Curios processes the queue on the first tick.
    public static void returnLegacyFootwear(net.minecraft.server.level.ServerPlayer player) {
        var type = top.theillusivec4.curios.impl.CuriosRegistry.INVENTORY.get();
        if (!player.hasData(type)) return;
        var pending = player.getData(type).getDroppingStacks().iterator();
        while (pending.hasNext()) {
            var stack = pending.next();
            if (stack.isEmpty()) continue;
            var item = stack.getItem();
            if (item != ItemRegistry.GOLDEN_AGLET.get() && item != ItemRegistry.AMETHYST_AGLET.get()
                && item != ItemRegistry.WATER_WALKING_BOOTS.get()) continue;
            pending.remove();
            // The vanilla inventory helper drops any overflow at the player's position.
            //? if >=26.3 {
            player.getInventory().placeItemBackInInventory(stack, net.minecraft.util.Prediction.SERVER_ONLY);
            //? } else {
            //player.getInventory().placeItemBackInInventory(stack);
            //? }
        }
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
                @Override public top.theillusivec4.curios.api.common.DropRule getDropRule(SlotContext slot, net.minecraft.world.damagesource.DamageSource source, boolean recentlyHit, ItemStack stack) {
                    return behavior.getDropRule(stack, slot(slot), slot.entity()) == DropRule.KEEP
                        ? top.theillusivec4.curios.api.common.DropRule.ALWAYS_KEEP
                        : top.theillusivec4.curios.api.common.DropRule.DEFAULT;
                }
                @Override public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slot, Identifier id, ItemStack stack) {
                    Multimap<Holder<Attribute>, AttributeModifier> out = HashMultimap.create();
                    if (slot.cosmetic()) return out;
                    behavior.forEachTrinketModifier(stack, slot(slot), slot.entity(), id, out::put);
                    behavior.forEachSlotModifier(slot.entity(), id, (name, modifier) -> out.put(SlotAttribute.getOrCreate(name.substring(name.indexOf('/') + 1)), modifier));
                    return out;
                }
            });
        }
    }
}

*///? }
