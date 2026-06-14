package com.yori3o.yo_relics.common.event;


import com.yori3o.yo_relics.common.YoRelicsClient;
import com.yori3o.yo_relics.common.client.RageHandler;
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.EffectRegistry;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.network.ServerSender;
import com.yori3o.yo_relics.common.server.SpellHandler;
import com.yori3o.yo_relics.common.util.PlayerCustomData;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import eu.pb4.trinkets.api.TrinketAttachment;

import eu.pb4.trinkets.api.TrinketsApi;



public class Events {

    private static final Identifier HEALTH_MODIFIER_ID = Identifier.fromNamespaceAndPath("yo_relics", "max_health_after_die_decrease");

    private static boolean useRageKeyWasDown = false;



	public static boolean netheriteShieldCheck(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof Player player)) return true;

        if (source.is(DamageTypes.ON_FIRE)) {
            TrinketAttachment tc = TrinketsApi.getAttachment(player);
            if (tc.isEquipped(ItemRegistry.NETHERITE_SHIELD) || tc.isEquipped(ItemRegistry.CELESTIAL_AEGIS)) {
                entity.clearFire();
                return false;
            }
        } else if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.HOT_FLOOR)) {
            TrinketAttachment tc = TrinketsApi.getAttachment(player);
            if (tc.isEquipped(ItemRegistry.NETHERITE_SHIELD) || tc.isEquipped(ItemRegistry.CELESTIAL_AEGIS)) {
                return false;
            }
        }
        return true;
	}

    public static boolean frostyShieldCheck(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof Player player)) return true;

        if (source.is(DamageTypes.FREEZE)) {
            TrinketAttachment tc = TrinketsApi.getAttachment(player);
            if (tc.isEquipped(ItemRegistry.FROSTY_SHIELD) || tc.isEquipped(ItemRegistry.CELESTIAL_AEGIS)) {
                return false;
            }
        }
        return true;
	}



    public static void witchVialCheckAttack(LivingEntity entity, DamageSource source) {
        if (source.is(DamageTypes.PLAYER_ATTACK)) {
            if (TrinketsApi.getAttachment(source.getEntity().asLivingEntity()).isEquipped(ItemRegistry.WITCH_VIAL)) {
                entity.addEffect(new MobEffectInstance(
                    MobEffects.POISON,
                    121,
                    0,
                    false,
                    true
                ));
            }
        }
	}

    public static void frostyShieldCheckAttack(LivingEntity entity, DamageSource source) {
        if (source.is(DamageTypes.PLAYER_ATTACK)) {
            TrinketAttachment tc = TrinketsApi.getAttachment(source.getEntity().asLivingEntity());
            if (tc.isEquipped(ItemRegistry.FROSTY_SHIELD) || tc.isEquipped(ItemRegistry.CELESTIAL_AEGIS)) {
                entity.addEffect(new MobEffectInstance(
                    EffectRegistry.FREEZE,
                    200,
                    0,
                    false,
                    true
                ));
            }
        }
	}



    public static void giveCrimsonCovenantRing(Player player) {
        if (!((PlayerCustomData) player).isCrimsonCovenantRingWasReceived()) {
            player.addItem(new ItemStack(ItemRegistry.CRIMSON_COVENANT_RING));
            ((PlayerCustomData) player).setCrimsonCovenantRingWasReceived(true); 
        }
    }

    public static void checkVoidAmuletCooldown(Player player) {
        long lastUse = ((PlayerCustomData) player).getVoidAmuletLastUse();
        if (player.level().getGameTime() - lastUse < CommonConfig.HANDLER.instance().voidAmuletCooldown * 20) {
            ServerSender.voidAmuletUse(player, lastUse);
        }
    }


    public static void checkCrimsonCovenantRingIsEquipped(Player player) {
        ServerSender.sendHardModeToPlayer(player, TrinketsApi.getAttachment(player).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING));
    }

    public static void rageTick(ClientLevel clientLevel) {
        RageHandler.tick(clientLevel);
    }

    public static void clientTick() {
        boolean down = YoRelicsClient.USE_RAGE.isDown();
        if (down && !useRageKeyWasDown) {
            RageHandler.useRageIfPossible();
        }

        useRageKeyWasDown = down;
    }

    public static void clearRageData() {
        RageHandler.clearData();
    }

    

    public static void decreasePlayerHealthAfterDeath(ServerPlayer oldPlayer, ServerPlayer entity) {
        if (TrinketsApi.getAttachment(entity).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING)) {

            AttributeInstance ai = entity.getAttribute(Attributes.MAX_HEALTH);
            AttributeInstance oldAi = oldPlayer.getAttribute(Attributes.MAX_HEALTH);

            if (oldAi.getValue() <= 6) {
                if (oldAi.hasModifier(HEALTH_MODIFIER_ID)) {
                    ai.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, oldAi.getModifier(HEALTH_MODIFIER_ID).amount(), Operation.ADD_VALUE));
                }
                return;
            }

            final int HEALTH_DECREASE_AFTER_DIE = CommonConfig.HANDLER.instance().crimsonCovenantRingHealthReduction;

            if (!oldAi.hasModifier(HEALTH_MODIFIER_ID)) {
                ai.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, HEALTH_DECREASE_AFTER_DIE, Operation.ADD_VALUE));
            } else {
                AttributeModifier attribute = oldAi.getModifier(HEALTH_MODIFIER_ID);
                double value = attribute.amount() + HEALTH_DECREASE_AFTER_DIE;
                ai.addOrReplacePermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, value, Operation.ADD_VALUE));
            }
        }
    }

    public static void copyAdditionalData(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        ((PlayerCustomData) newPlayer).setCrimsonCovenantRingWasReceived(true);
    }


    public static void tickSpellParticleManagers(ServerLevel serverLevel) {
        SpellHandler.tick(serverLevel);
    }

    public static void updateSpellbooksAttributes() {
        ItemRegistry.FIRE_SPELLBOOK.updateAttributes();
        ItemRegistry.FROSTY_SPELLBOOK.updateAttributes();
        ItemRegistry.NATURE_SPELLBOOK.updateAttributes();
    }
}