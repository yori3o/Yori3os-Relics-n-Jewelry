package com.yori3o.yo_relics.tests;

import com.yori3o.yo_relics.common.item.type.SpellbookItem;
import com.yori3o.yo_relics.common.spell.SpellId;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.*;
import net.minecraft.world.item.Item;

public final class RegressionItems implements ModInitializer {
  public static SpellbookItem DUAL_BOOK;

  @Override
  public void onInitialize() {
    var id = Identifier.fromNamespaceAndPath("yo_relics_regression", "dual_book");
    DUAL_BOOK =
        Registry.register(
            BuiltInRegistries.ITEM,
            id,
            new SpellbookItem(
                new Item.Properties()
                    .setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), id))
                    .stacksTo(1),
                SpellId.FIRE,
                SpellId.FROSTY));
    com.yori3o.yo_relics.impl.EquipmentPlatform.register();
  }
}
