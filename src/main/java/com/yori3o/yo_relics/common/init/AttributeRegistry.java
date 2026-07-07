package com.yori3o.yo_relics.common.init;


import com.yori3o.yo_relics.common.YoRelics;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.ai.attributes.Attribute.Sentiment;



public class AttributeRegistry {

    
    /*public static final Holder<Attribute> FIRE_SPELL_DAMAGE =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "fire_spell_damage"),
            new RangedAttribute("attribute.name.yo_relics.fire_spell_damage", 0.0D, 0.0D, 1024.0D).setSyncable(true)
    );
    public static final Holder<Attribute> FROSTY_SPELL_DAMAGE =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "frosty_spell_damage"),
            new RangedAttribute("attribute.name.yo_relics.frosty_spell_damage", 0.0D, 0.0D, 1024.0D).setSyncable(true)
    );
    public static final Holder<Attribute> NATURE_SPELL_DAMAGE =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "nature_spell_damage"),
            new RangedAttribute("attribute.name.yo_relics.nature_spell_damage", 0.0D, 0.0D, 1024.0D).setSyncable(true)
    );*/
    public static final Holder<Attribute> SPELL_DAMAGE =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "spell_damage"),
            new RangedAttribute("attribute.name.yo_relics.spell_damage", 0.0D, 0.0D, 1024.0D).setSyncable(true)
    );
    
    public static final Holder<Attribute> SPELL_COOLDOWN =  register(
            Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "spell_cooldown"),
            new RangedAttribute("attribute.name.yo_relics.spell_cooldown", 0.0D, 0.0D, 1024.0D).setSyncable(true).setSentiment(Sentiment.NEGATIVE)
    );
    
    private static Holder<Attribute> register(Identifier id, Attribute attribute) {
        Holder<Attribute> registered = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id, attribute);

        return registered;
    }

    public static void register() {}
}
