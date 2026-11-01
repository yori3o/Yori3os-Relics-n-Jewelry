//? if fabric {
package com.yori3o.yo_relics.impl;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
public final class PlatformRegistries {
    public static <T> java.util.function.Supplier<net.minecraft.core.component.DataComponentType<T>> component(Identifier id, java.util.function.Supplier<net.minecraft.core.component.DataComponentType<T>> factory) { var type = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, factory.get()); return () -> type; }
    public static <T extends Item> java.util.function.Supplier<T> item(Identifier id, java.util.function.Supplier<T> factory) { T item = Registry.register(BuiltInRegistries.ITEM, id, factory.get()); return () -> item; }
    public static Holder<Attribute> attribute(Identifier id, Attribute attribute) { return Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id, attribute); }
    public static Holder<MobEffect> effect(Identifier id, MobEffect effect) { return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id, effect); }
}
//? } else {
/*package com.yori3o.yo_relics.impl;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.IEventBus;
public final class PlatformRegistries {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "yo_relics");
    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, "yo_relics");
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "yo_relics");
    private static final DeferredRegister<net.minecraft.core.component.DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "yo_relics");
    public static void attach(IEventBus bus) { COMPONENTS.register(bus); ITEMS.register(bus); ATTRIBUTES.register(bus); EFFECTS.register(bus); }
    public static <T> java.util.function.Supplier<net.minecraft.core.component.DataComponentType<T>> component(Identifier id, java.util.function.Supplier<net.minecraft.core.component.DataComponentType<T>> factory) { return COMPONENTS.register(id.getPath(), factory); }
    public static <T extends Item> java.util.function.Supplier<T> item(Identifier id, java.util.function.Supplier<T> factory) { return ITEMS.register(id.getPath(), factory); }
    public static Holder<Attribute> attribute(Identifier id, Attribute attribute) { return ATTRIBUTES.register(id.getPath(), () -> attribute); }
    public static Holder<MobEffect> effect(Identifier id, MobEffect effect) { return EFFECTS.register(id.getPath(), () -> effect); }
}
*///? }
