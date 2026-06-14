package com.yori3o.yo_relics.common.item;


import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.item.type.SpellbookItem;
import com.yori3o.yo_relics.common.config.CommonConfig;

import net.minecraft.world.item.Item;



public class FrostySpellbook extends SpellbookItem {
    

    public FrostySpellbook(Item.Properties settings) {
        super(settings);
        updateAttributes();
    }

    @Override
    public void updateAttributes() {
        this.setAttributes(
            CommonConfig.HANDLER.instance().frostySpellDamage,
            CommonConfig.HANDLER.instance().frostySpellCooldown,
            CommonConfig.HANDLER.instance().frostySpellXpCost,
            "frosty",
            AttributeRegistry.FROSTY_SPELL_DAMAGE
        );
    }
}