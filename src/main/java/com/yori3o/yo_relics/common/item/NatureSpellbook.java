package com.yori3o.yo_relics.common.item;


import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.item.type.SpellbookItem;
import com.yori3o.yo_relics.common.config.CommonConfig;

import net.minecraft.world.item.Item;



public class NatureSpellbook extends SpellbookItem {
    

    public NatureSpellbook(Item.Properties settings) {
        super(settings);
        updateAttributes();
    }

    @Override
    public void updateAttributes() {
        this.setAttributes(
            CommonConfig.HANDLER.instance().natureSpellDamage,
            CommonConfig.HANDLER.instance().natureSpellCooldown,
            CommonConfig.HANDLER.instance().natureSpellXpCost,
            "nature",
            AttributeRegistry.NATURE_SPELL_DAMAGE
        );
    }
}