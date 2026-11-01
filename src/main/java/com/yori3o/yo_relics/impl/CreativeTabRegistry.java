//? if fabric {
package com.yori3o.yo_relics.impl;

import com.yori3o.yo_relics.common.YoRelics;
import com.yori3o.yo_relics.common.init.ItemRegistry;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

public class CreativeTabRegistry {

    public static final ResourceKey<CreativeModeTab> CUSTOM_ITEM_GROUP_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "yo_relics"));
    public static final CreativeModeTab CUSTOM_ITEM_GROUP = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ItemRegistry.CRIMSON_COVENANT_RING.get()))
            .title(Component.translatable("item_group.yo_relics"))
            .build();

    public static void register() {
        
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CUSTOM_ITEM_GROUP_KEY, CUSTOM_ITEM_GROUP);
        
        CreativeModeTabEvents.modifyOutputEvent(CUSTOM_ITEM_GROUP_KEY).register(itemGroup -> {

            itemGroup.accept(ItemRegistry.NETHERITE_RING.get());
            itemGroup.accept(ItemRegistry.DIAMOND_RING.get());
            itemGroup.accept(ItemRegistry.EMERALD_RING.get());
            itemGroup.accept(ItemRegistry.AMETHYST_RING.get());
            itemGroup.accept(ItemRegistry.QUARTZ_RING.get());

            itemGroup.accept(ItemRegistry.GOLDEN_AGLET.get());
            itemGroup.accept(ItemRegistry.AMETHYST_AGLET.get());

            itemGroup.accept(ItemRegistry.HUNTER_BELT.get());
            itemGroup.accept(ItemRegistry.REINFORCED_HUNTER_BELT.get());

            itemGroup.accept(ItemRegistry.SUN_AMULET.get());
            itemGroup.accept(ItemRegistry.WITCH_VIAL.get());
            itemGroup.accept(ItemRegistry.VOID_AMULET.get());
            itemGroup.accept(ItemRegistry.FALLEN_ARCHER_QUIVER.get());
            itemGroup.accept(ItemRegistry.WATER_WALKING_BOOTS.get());
            itemGroup.accept(ItemRegistry.ANCIENT_WISDOM.get());
            
            itemGroup.accept(ItemRegistry.NETHERITE_SHIELD.get());
            itemGroup.accept(ItemRegistry.FROSTY_SHIELD.get());
            itemGroup.accept(ItemRegistry.DISTORTED_SHIELD.get());
            itemGroup.accept(ItemRegistry.CELESTIAL_AEGIS.get());
            
            itemGroup.accept(ItemRegistry.FIRE_SPELLBOOK.get());
            itemGroup.accept(ItemRegistry.FROSTY_SPELLBOOK.get());
            itemGroup.accept(ItemRegistry.NATURE_SPELLBOOK.get());

            itemGroup.accept(ItemRegistry.MAGE_HAT.get());
            
            itemGroup.accept(ItemRegistry.CRIMSON_COVENANT_RING.get());
            
        });
    }

}
//? } else {
/*package com.yori3o.yo_relics.impl;
import com.yori3o.yo_relics.common.init.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.IEventBus;
public final class CreativeTabRegistry {
 private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "yo_relics");
 public static void register() { TABS.register("yo_relics", () -> CreativeModeTab.builder().icon(() -> new ItemStack(ItemRegistry.CRIMSON_COVENANT_RING.get())).title(Component.translatable("item_group.yo_relics")).displayItems((params, output) -> CreativeItems.accept(output::accept)).build()); }
 public static void attach(IEventBus bus) { TABS.register(bus); }
}
*///? }
