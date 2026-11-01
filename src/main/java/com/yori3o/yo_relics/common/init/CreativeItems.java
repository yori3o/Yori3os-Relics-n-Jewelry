package com.yori3o.yo_relics.common.init;

import net.minecraft.world.item.Item;

public final class CreativeItems {
  public static void accept(java.util.function.Consumer<Item> out) {
    out.accept(ItemRegistry.NETHERITE_RING.get());
    out.accept(ItemRegistry.DIAMOND_RING.get());
    out.accept(ItemRegistry.EMERALD_RING.get());
    out.accept(ItemRegistry.AMETHYST_RING.get());
    out.accept(ItemRegistry.QUARTZ_RING.get());
    out.accept(ItemRegistry.GOLDEN_AGLET.get());
    out.accept(ItemRegistry.AMETHYST_AGLET.get());
    out.accept(ItemRegistry.HUNTER_BELT.get());
    out.accept(ItemRegistry.REINFORCED_HUNTER_BELT.get());
    out.accept(ItemRegistry.SUN_AMULET.get());
    out.accept(ItemRegistry.WITCH_VIAL.get());
    out.accept(ItemRegistry.VOID_AMULET.get());
    out.accept(ItemRegistry.FALLEN_ARCHER_QUIVER.get());
    out.accept(ItemRegistry.WATER_WALKING_BOOTS.get());
    out.accept(ItemRegistry.ANCIENT_WISDOM.get());
    out.accept(ItemRegistry.NETHERITE_SHIELD.get());
    out.accept(ItemRegistry.FROSTY_SHIELD.get());
    out.accept(ItemRegistry.DISTORTED_SHIELD.get());
    out.accept(ItemRegistry.CELESTIAL_AEGIS.get());
    out.accept(ItemRegistry.FIRE_SPELLBOOK.get());
    out.accept(ItemRegistry.FROSTY_SPELLBOOK.get());
    out.accept(ItemRegistry.NATURE_SPELLBOOK.get());
    out.accept(ItemRegistry.MAGE_HAT.get());
    out.accept(ItemRegistry.CRIMSON_COVENANT_RING.get());
  }
}
