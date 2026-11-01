//? if fabric {
package com.yori3o.yo_relics.impl;
import net.minecraft.client.KeyMapping;
public final class PlatformKeyMappingRegistry {
 public static final java.util.List<KeyMapping> KEYS = new java.util.ArrayList<>();
 public static void register(KeyMapping key) { net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(key); }
}
//? } else {
/*package com.yori3o.yo_relics.impl;
import net.minecraft.client.KeyMapping;
public final class PlatformKeyMappingRegistry {
 public static final java.util.List<KeyMapping> KEYS = new java.util.ArrayList<>();
 public static void register(KeyMapping key) { KEYS.add(key); }
}

*///? }
