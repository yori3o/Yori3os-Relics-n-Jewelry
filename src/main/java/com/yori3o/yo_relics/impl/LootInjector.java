//? if fabric {
package com.yori3o.yo_relics.impl;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import com.yori3o.yo_relics.common.RelicLoot;
public final class LootInjector {
 public static void register() { LootTableEvents.MODIFY.register((key, table, source, registries) -> RelicLoot.append(key.identifier(), table::pool)); }
}
//? } else {
/*package com.yori3o.yo_relics.impl;
import com.yori3o.yo_relics.common.RelicLoot;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
public final class LootInjector {
 public static void register() { NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> RelicLoot.append(event.getName(), event.getTable()::addPool)); }
}
*///? }
