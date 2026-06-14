package com.yori3o.yo_relics.common.item;


import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.item.type.SpellbookItem;
import com.yori3o.yo_relics.common.config.CommonConfig;

import net.minecraft.world.item.Item;



public class FireSpellbook extends SpellbookItem {
    

    public FireSpellbook(Item.Properties settings) {
        super(settings);
        updateAttributes();
    }

    @Override
    public void updateAttributes() {
        this.setAttributes(
            CommonConfig.HANDLER.instance().fireSpellDamage,
            CommonConfig.HANDLER.instance().fireSpellCooldown,
            CommonConfig.HANDLER.instance().fireSpellXpCost,
            "fire",
            AttributeRegistry.FIRE_SPELL_DAMAGE
        );
    }
}