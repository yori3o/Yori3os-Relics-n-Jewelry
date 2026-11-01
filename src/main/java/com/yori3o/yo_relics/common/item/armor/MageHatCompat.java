//? if >=26.1 {
package com.yori3o.yo_relics.common.item.armor;
import net.minecraft.world.item.Item;
/** Loaded only when GeckoLib is present; its implementation type stays out of core verification. */
public final class MageHatCompat {
 public static Item create(Item.Properties properties) { return new MageHatGeckolib(properties); }
}
//? }
