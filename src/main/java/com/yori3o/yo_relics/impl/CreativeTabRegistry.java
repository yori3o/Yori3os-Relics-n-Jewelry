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
            .icon(() -> new ItemStack(ItemRegistry.CRIMSON_COVENANT_RING))
            .title(Component.translatable("item_group.yo_relics"))
            .build();

    public static void register() {
        
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CUSTOM_ITEM_GROUP_KEY, CUSTOM_ITEM_GROUP);
        
        CreativeModeTabEvents.modifyOutputEvent(CUSTOM_ITEM_GROUP_KEY).register(itemGroup -> {

            itemGroup.accept(ItemRegistry.NETHERITE_RING);
            itemGroup.accept(ItemRegistry.DIAMOND_RING);
            itemGroup.accept(ItemRegistry.EMERALD_RING);
            itemGroup.accept(ItemRegistry.AMETHYST_RING);
            itemGroup.accept(ItemRegistry.QUARTZ_RING);

            itemGroup.accept(ItemRegistry.GOLDEN_AGLET);
            itemGroup.accept(ItemRegistry.AMETHYST_AGLET);

            itemGroup.accept(ItemRegistry.HUNTER_BELT);
            itemGroup.accept(ItemRegistry.REINFORCED_HUNTER_BELT);

            itemGroup.accept(ItemRegistry.SUN_AMULET);
            itemGroup.accept(ItemRegistry.WITCH_VIAL);
            itemGroup.accept(ItemRegistry.VOID_AMULET);
            itemGroup.accept(ItemRegistry.FALLEN_ARCHER_QUIVER);
            itemGroup.accept(ItemRegistry.WATER_WALKING_BOOTS);
            itemGroup.accept(ItemRegistry.ANCIENT_WISDOM);
            
            itemGroup.accept(ItemRegistry.NETHERITE_SHIELD);
            itemGroup.accept(ItemRegistry.FROSTY_SHIELD);
            itemGroup.accept(ItemRegistry.DISTORTED_SHIELD);
            itemGroup.accept(ItemRegistry.CELESTIAL_AEGIS);
            
            itemGroup.accept(ItemRegistry.FIRE_SPELLBOOK);
            itemGroup.accept(ItemRegistry.FROSTY_SPELLBOOK);
            itemGroup.accept(ItemRegistry.NATURE_SPELLBOOK);

            itemGroup.accept(ItemRegistry.MAGE_HAT);
            
            itemGroup.accept(ItemRegistry.CRIMSON_COVENANT_RING);
            
        });
    }

}
