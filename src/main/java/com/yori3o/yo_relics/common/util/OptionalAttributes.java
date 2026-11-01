package com.yori3o.yo_relics.common.util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
public final class OptionalAttributes {
 public static Holder<Attribute> find(String path) {
    var id = Identifier.fromNamespaceAndPath("puffish_attributes", path);
    //? if >=26.1 {
    return BuiltInRegistries.ATTRIBUTE.get(id).orElse(null);
    //? } else {
    /*return BuiltInRegistries.ATTRIBUTE.getHolder(id).orElse(null);
    *///? }
 }
}
