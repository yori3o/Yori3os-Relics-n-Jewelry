plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.2-fabric"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    // Makes version- and loader-specific properties apply from `stoncutter.properties.toml`
    properties {
        tags(version, loader)
    }

    // Adds constants to Stonecutter comments (i.e. for `//? if fabric {...`)
    constants {
        match(loader, "fabric", "neoforge")
    }

    swaps["mod_version"] = "\"${properties.get<String>("mod.version")}\";"
    swaps["minecraft"] = "\"${node.metadata.version}\";"
    constants["release"] = properties.get<String>("mod.id") != "template"
    dependencies["fapi"] = properties.getOrNull<String>("deps.fabric_api") ?: "0"

    replacements {
        string(current.parsed >= "26.4") {
            replace("RegisterGuiLayersEvent", "RegisterHudLayersEvent")
        }
        string(current.parsed >= "26.4") {
            replace("net.minecraft.client.renderer.RenderPipelines", "net.minecraft.client.renderer.pipeline.RenderPipelines")
            replace("RenderPipelines.GUI_TEXTURED", "net.minecraft.client.gui.GuiPipeline.TEXTURED")
            replace("ByteBufCodecs.fromCodec(SPELL_LIST_CODEC)", "ByteBufCodecs.fromCodecWithRegistries(SPELL_LIST_CODEC)")
            replace("forUI(SoundRegistry.RAGE_USED, 1f)", "forUI(net.minecraft.core.Holder.direct(SoundRegistry.RAGE_USED))")
            replace("forUI(SoundRegistry.RAGE_FILLED, 1f)", "forUI(net.minecraft.core.Holder.direct(SoundRegistry.RAGE_FILLED))")
            replace("SpellMenuWidget::extractRenderState", "gui -> SpellMenuWidget.extractRenderState(gui, gui.deltaTracker())")
            replace("DashCooldownWidget::extractRenderState", "gui -> DashCooldownWidget.extractRenderState(gui, gui.deltaTracker())")
            replace("VoidAmuletCooldownWidget::extractRenderState", "gui -> VoidAmuletCooldownWidget.extractRenderState(gui, gui.deltaTracker())")
            replace("RageBarWidget::extractRenderState", "gui -> RageBarWidget.extractRenderState(gui, gui.deltaTracker())")
            replace("SpellCooldownWidget::extractRenderState", "gui -> SpellCooldownWidget.extractRenderState(gui, gui.deltaTracker())")
        }
        string(current.parsed <= "26.1") {
            replace("getHealthDamage()", "getNewDamage()")
        }
        string(current.parsed >= "26.2") {
            replace("net.minecraft.world.entity.EntityType.PLAYER", "net.minecraft.world.entity.EntityTypes.PLAYER")
        }
        string(current.parsed >= "26.3") {
            replace("net.minecraft.world.level.storage.loot.providers.number.ConstantValue", "net.minecraft.world.level.storage.loot.providers.number.floats.ConstantValue")
            replace("ConstantValue.exactly(1.0F)", "net.minecraft.core.Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(1))")
            replace("InputConstants.Type.KEYSYM", "InputConstants.Type.KEYBOARD")
        }
        string(current.parsed < "26.1") {
            replace("net.fabricmc.fabric.api.client.keymapping.v1", "net.fabricmc.fabric.api.client.keybinding.v1")
            replace("KeyMappingHelper", "KeyBindingHelper")
            replace("net.fabricmc.fabric.api.creativetab.v1", "net.fabricmc.fabric.api.itemgroup.v1")
            replace("CreativeModeTabEvents", "ItemGroupEvents")
            replace("FabricCreativeModeTab", "FabricItemGroup")
            replace("clientboundPlay()", "playS2C()")
            replace("serverboundPlay()", "playC2S()")
            replace("modifyOutputEvent", "modifyEntriesEvent")
            replace("key.identifier()", "key.location()")
            replace(".isClientSide()", ".isClientSide")
            replace("FMLLoader.getCurrent().getDist()", "net.neoforged.fml.loading.FMLEnvironment.dist")
            replace("Minecraft.getInstance().hasShiftDown()", "net.minecraft.client.gui.screens.Screen.hasShiftDown()")
            replace("getOverworldClockTime()", "getDayTime()")
            replace("START_LEVEL_TICK", "START_WORLD_TICK")
            replace("registerKeyMapping", "registerKeyBinding")
            replace("DASH.location()", "DASH.getLocation()")
            replace("RAGE_FILLED.location()", "RAGE_FILLED.getLocation()")
            replace("RAGE_USED.location()", "RAGE_USED.getLocation()")
            replace("CRIMSON_COVENANT_RING_EQUIPPED.location()", "CRIMSON_COVENANT_RING_EQUIPPED.getLocation()")
        }
        string(current.parsed < "26.1") {
            replace("Identifier", "ResourceLocation")
        }
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }

        // The accessory API keeps this method name even when Minecraft calls the type ResourceLocation.
        string(true) { replace("SlotAttributes.getResourceLocation", "SlotAttributes.getIdentifier") }

        string(current.parsed >= "26.1") {
            replace("classTweaker v2 named", "classTweaker v2 official")
        }
    }
}
