package com.yori3o.yo_relics.common.config;


import com.yori3o.yo_relics.common.YoRelics;
import com.yori3o.yo_relics.common.network.ServerSender;
import com.yori3o.yo_relics.common.util.LoggerUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.loader.api.FabricLoader;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.autogen.AutoGen;
import dev.isxander.yacl3.config.v2.api.autogen.FloatSlider;
import dev.isxander.yacl3.config.v2.api.autogen.IntSlider;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;



public class CommonConfig {

    public static ConfigClassHandler<CommonConfig> HANDLER = ConfigClassHandler.createBuilder(CommonConfig.class)
            .id(Identifier.fromNamespaceAndPath(YoRelics.MOD_ID, "common_config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("yo_relics-common.json5"))
                    .setJson5(true)
                    .build())
            .build();
    
    @AutoGen(group = "jewelry", category = "common")
    @FloatSlider(min = 0, max = 10, step = 0.01f)
    @SerialEntry
    public float amethystRingOxygenBonus = 0.6f;

    @AutoGen(group = "jewelry", category = "common")
    @FloatSlider(min = 0, max = 10, step = 0.01f)
    @SerialEntry
    public float diamondRingDamageBonus = 1f;

    @AutoGen(group = "jewelry", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float emeraldRingHealthBonus = 2f;

    @AutoGen(group = "jewelry", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float netheriteRingArmorBonus = 3f;

    @AutoGen(group = "jewelry", category = "common")
    @FloatSlider(min = 0, max = 2, step = 0.01f)
    @SerialEntry
    public float quartzRingBlockBreakSpeedBonus = 0.15f;

    @AutoGen(group = "jewelry", category = "common")
    @FloatSlider(min = 0, max = 1, step = 0.01f)
    @SerialEntry
    public float goldenAgletSpeedBonus = 0.05f;

    @AutoGen(group = "jewelry", category = "common")
    @IntSlider(min = 0, max = 10, step = 1)
    @SerialEntry
    public int amethystAgletSafeFallDistanceBonus = 2;

    
    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float distortedShieldArmorBonus = 2f;

    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float frostyShieldArmorBonus = 7f;

    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = 0, max = 1, step = 0.1f)
    @SerialEntry
    public float frostyShieldKnockbackResistanceBonus = 0.2f;

    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = -1, max = 1, step = 0.01f)
    @SerialEntry
    public float frostyShieldSpeedBonus = -0.15f;

    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float netheriteShieldArmorBonus = 4f;

    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = 0, max = 1f, step = 0.1f)
    @SerialEntry
    public float netheriteShieldKnockbackResistanceBonus = 1f;
    
    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = 0, max = 1, step = 0.1f)
    @SerialEntry
    public float celestialAegisKnockbackResistanceBonus = 1f;

    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float celestialAegisArmorBonus = 8f;

    @AutoGen(group = "shields", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float celestialAegisHealthBonus = 4f;

    @AutoGen(group = "shields", category = "common")
    @IntSlider(min = 0, max = 30, step = 1)
    @SerialEntry
    public int dashDistortedShieldCooldown = 5;

    @AutoGen(group = "shields", category = "common")
    @IntSlider(min = 0, max = 30, step = 1)
    @SerialEntry
    public int dashCelestialAegisCooldown = 4;

    
    @AutoGen(group = "relics", category = "common")
    @FloatSlider(min = 0, max = 1, step = 0.01f)
    @SerialEntry
    public float fallenArcherQuiverDamageBonus = 0.1f;

    @AutoGen(group = "relics", category = "common")
    @FloatSlider(min = 0, max = 1, step = 0.01f)
    @SerialEntry
    public float fallenArcherQuiverStealthBonus = 0.2f;

    @AutoGen(group = "relics", category = "common")
    @FloatSlider(min = 0, max = 1, step = 0.01f)
    @SerialEntry
    public float fallenArcherQuiverSaveArrowChance = 0.3f;

    
    @AutoGen(group = "relics", category = "common")
    @FloatSlider(min = -1, max = 1, step = 0.01f)
    @SerialEntry
    public float sunAmuletSpellDamageBonus = 0.05f;

    @AutoGen(group = "relics", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float hunterBeltArmorBonus = 1f;

    @AutoGen(group = "relics", category = "common")
    @IntSlider(min = 0, max = 100, step = 1)
    @SerialEntry
    public int hunterBeltLootingChanceBonus = 40;

    @AutoGen(group = "relics", category = "common")
    @FloatSlider(min = 0, max = 10, step = 1f)
    @SerialEntry
    public float reinforcedHunterBeltArmorBonus = 2f;

    @AutoGen(group = "relics", category = "common")
    @IntSlider(min = 0, max = 100, step = 1)
    @SerialEntry
    public int reinforcedHunterBeltLootingChanceBonus = 60;

    @AutoGen(group = "relics", category = "common")
    @IntSlider(min = 0, max = 10, step = 1)
    @SerialEntry
    public int reinforcedHunterBeltAmuletSlotBonus = 1;

    @AutoGen(group = "relics", category = "common")
    @IntSlider(min = 0, max = 400, step = 1)
    @SerialEntry
    public int voidAmuletCooldown = 180;

    @AutoGen(group = "relics", category = "common")
    @IntSlider(min = -10, max = 10, step = 1)
    @SerialEntry
    public int voidAmuletHealthReduction = -1;

    @AutoGen(group = "relics", category = "common")
    @FloatSlider(min = -1, max = 1, step = 1)
    @SerialEntry
    public float ancientWisdomSpellCooldown = -0.07f;


    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 30, step = 1)
    @SerialEntry
    public int fireSpellCooldown = 8;

    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 40, step = 1)
    @SerialEntry
    public int fireSpellXpCost = 3;

    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 10, step = 1)
    @SerialEntry
    public int fireSpellDamage = 3;


    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 30, step = 1)
    @SerialEntry
    public int frostySpellCooldown = 10;

    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 40, step = 1)
    @SerialEntry
    public int frostySpellXpCost = 4;

    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 10, step = 1)
    @SerialEntry
    public int frostySpellDamage = 5;


    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 30, step = 1)
    @SerialEntry
    public int natureSpellCooldown = 11;

    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 40, step = 1)
    @SerialEntry
    public int natureSpellXpCost = 7;

    @AutoGen(group = "spellbooks", category = "common")
    @IntSlider(min = 0, max = 10, step = 1)
    @SerialEntry
    public int natureSpellDamage = 8;


    @AutoGen(group = "crimson_covenant_ring", category = "common")
    @FloatSlider(min = 0, max = 5, step = 0.01f)
    @SerialEntry
    public float crimsonCovenantRingDamageMultiplier = 1.40f;

    @AutoGen(group = "crimson_covenant_ring", category = "common")
    @IntSlider(min = -10, max = 10, step = 1)
    @SerialEntry
    public int crimsonCovenantRingHealthReduction = -1;



    public static void copyConfig(CommonConfig from, CommonConfig to) {
        for (Field field : CommonConfig.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }

            field.setAccessible(true);

            try {
                field.set(to, field.get(from));
            } catch (IllegalAccessException e) {
                LoggerUtil.errorWithException("Failed to copy field " + field.getName(), e);
            }
        }
    }

    public static void sendCommonConfigToAllPlayersInMultiplayer() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer().isPublished()) {
            MinecraftServer server = mc.getSingleplayerServer();
            if (server != null) {
                List<ServerPlayer> players = server.getPlayerList().getPlayers();
                ServerPlayer host = server.getPlayerList().getPlayer(mc.player.getUUID());
                for (ServerPlayer p : players) {
                    if (host != null && p.getUUID().equals(host.getUUID())) continue;
                    ServerSender.sendCommonConfig(p, HANDLER.instance());
                }
            }
        }
    }
}