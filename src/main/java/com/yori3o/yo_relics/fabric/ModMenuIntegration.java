//? if fabric {
package com.yori3o.yo_relics.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> com.yori3o.yo_relics.common.config.ConfigScreenFactory.create(parent);
    }
}

//? }
