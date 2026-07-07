package com.yori3o.yo_relics.common.mixin;


import com.yori3o.yo_relics.common.client.RageHandler;
import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.util.PlayerCustomData;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import eu.pb4.trinkets.api.TrinketsApi;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;



@Mixin(Player.class)
public abstract class PlayerMixin implements PlayerCustomData {

    private long voidAmuletLastUse = -(long)(CommonConfig.HANDLER.instance().voidAmuletCooldown * 20);

    @Unique
    private boolean isCrimsonCovenantRingWasReceived;




    @Override
    public void setCrimsonCovenantRingWasReceived(boolean bl) {
        isCrimsonCovenantRingWasReceived = bl;
    }
    @Override
    public boolean isCrimsonCovenantRingWasReceived() {
        return isCrimsonCovenantRingWasReceived;
    }

    @Override
    public void setVoidAmuletLastUse(long ticks) {
        voidAmuletLastUse = ticks;
    }
    @Override
    public long getVoidAmuletLastUse() {
        return voidAmuletLastUse;
    }



    @ModifyReturnValue(method = "createAttributes", at = @At("RETURN"))
    private static AttributeSupplier.Builder yo_relics_addSpellAttr(AttributeSupplier.Builder builder) {
        return builder
            /* .add(AttributeRegistry.FIRE_SPELL_DAMAGE)
            .add(AttributeRegistry.FROSTY_SPELL_DAMAGE)
            .add(AttributeRegistry.NATURE_SPELL_DAMAGE)*/
            .add(AttributeRegistry.SPELL_DAMAGE)
            .add(AttributeRegistry.SPELL_COOLDOWN);
    }



    @Inject(
        method = "readAdditionalSaveData",
        at = @At("TAIL")
    )
    private void readMyData(ValueInput input, CallbackInfo ci) {
        this.isCrimsonCovenantRingWasReceived = input.getBooleanOr("CrimsonCovenantRingWasReceived", false);
        this.voidAmuletLastUse = input.getLongOr("VoidAmuletLastUse", -9999);  
    }

    @Inject(
        method = "addAdditionalSaveData",
        at = @At("TAIL")
    )
    private void writeMyData(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("CrimsonCovenantRingWasReceived", this.isCrimsonCovenantRingWasReceived);
        output.putLong("VoidAmuletLastUse", this.voidAmuletLastUse);
    }



    @SuppressWarnings("deprecation")
    @Redirect(
        method = "attack",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
        )
    )
    private boolean redirectHurt(Entity entity, DamageSource source, float amount) {
        boolean result = entity.hurtOrSimulate(source, amount);

        if (entity.level().isClientSide()) {
            if (entity instanceof Monster) {
                RageHandler.playerAttack((ClientLevel)entity.level());
            }
        }

        return result;
    }



    @Inject(method = "animateHurt", at = @At("TAIL"))
    private void onAnimateHurt(float f, CallbackInfo ci) {
        Player player = (Player)(Object)this;
        if (!player.level().isClientSide()) return;

        RageHandler.playerDamageTaken((ClientLevel)player.level());
    }



    @ModifyVariable(
        method = "hurtServer",
        at = @At("HEAD"),
        argsOnly = true
    )
    private float onHurtServer(float damage, ServerLevel serverLevel, DamageSource damageSource) {
        Player player = (Player)(Object)this;
            if (TrinketsApi.getAttachment(player).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING)) {
                return damage * CommonConfig.HANDLER.instance().crimsonCovenantRingDamageMultiplier;
            }
        
        return damage;
    }

}