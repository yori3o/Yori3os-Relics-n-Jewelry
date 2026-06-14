package com.yori3o.yo_relics.common;


import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.init.EffectRegistry;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.sound.SoundRegistry;
import com.yori3o.yo_relics.impl.CreativeTabRegistry;
import com.yori3o.yo_relics.impl.LootInjector;
import com.yori3o.yo_relics.impl.PlatformUtil;



public class YoRelics {

	public static final String MOD_ID = "yo_relics";
    
    
	public void init() {

        CommonConfig.HANDLER.load();

        ItemRegistry.register();
        LootInjector.register();
        CreativeTabRegistry.register();

        EffectRegistry.register();
        AttributeRegistry.register();

        SoundRegistry.register();
        
        if (PlatformUtil.isClient()) {
            YoRelicsClient.clientInit();
        }

	}
}