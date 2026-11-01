package com.yori3o.yo_relics.common.mixin;

import com.yori3o.yo_relics.common.config.CommonConfig;
import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.util.PlayerCustomData;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
//? if >=26.1 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//? } else {
/*import net.minecraft.nbt.CompoundTag;
*///? }

import com.yori3o.yo_relics.common.accessory.Equipment;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

@Mixin(Player.class)
public abstract class PlayerMixin implements PlayerCustomData {

    @Unique
    private long voidAmuletLastUse = -(long)(com.yori3o.yo_relics.common.config.GameRules.server().voidAmuletCooldown * 20);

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

    //? if fabric {
    @ModifyReturnValue(method = "createAttributes", at = @At("RETURN"))
    private static AttributeSupplier.Builder yo_relics_addSpellAttr(AttributeSupplier.Builder builder) {
        AttributeRegistry.all().forEach(builder::add);
        return builder;
    }

    //? }
    @Inject(
        method = "readAdditionalSaveData",
        at = @At("TAIL")
    )
    //? if >=26.1 {
    private void readMyData(ValueInput input, CallbackInfo ci) {
        this.isCrimsonCovenantRingWasReceived = input.getBooleanOr("CrimsonCovenantRingWasReceived", false);
        this.voidAmuletLastUse = input.getLongOr("VoidAmuletLastUse", -9999);
    //? } else {
    /*private void readMyData(CompoundTag input, CallbackInfo ci) {
        this.isCrimsonCovenantRingWasReceived = input.getBoolean("CrimsonCovenantRingWasReceived");
        this.voidAmuletLastUse = input.contains("VoidAmuletLastUse") ? input.getLong("VoidAmuletLastUse") : -9999;
    *///? }  
    }

    @Inject(
        method = "addAdditionalSaveData",
        at = @At("TAIL")
    )
    //? if >=26.1 {
    private void writeMyData(ValueOutput output, CallbackInfo ci)
    //? } else {
    /*private void writeMyData(CompoundTag output, CallbackInfo ci)
    *///? }
    {
        output.putBoolean("CrimsonCovenantRingWasReceived", this.isCrimsonCovenantRingWasReceived);
        output.putLong("VoidAmuletLastUse", this.voidAmuletLastUse);
    }

    @ModifyVariable(
        //? if >=26.1 {
        method = "hurtServer",
        //? } else {
        /*method = "hurt",
        *///? }
        at = @At("HEAD"),
        argsOnly = true
    )
    //? if >=26.1 {
    private float onHurtServer(float damage, ServerLevel serverLevel, DamageSource damageSource)
    //? } else {
    /*private float onHurtServer(float damage, DamageSource damageSource)
    *///? }
    {
        Player player = (Player)(Object)this;
        // Administrative /kill must keep vanilla's finite, unconditional damage.
        if (damageSource.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) return damage;
            if (Equipment.of(player).isEquipped(ItemRegistry.CRIMSON_COVENANT_RING.get())) {
                return com.yori3o.yo_relics.common.util.AbilityRules.scaleDamage(
                    damage, com.yori3o.yo_relics.common.config.GameRules.forLevel(player.level()).crimsonCovenantRingDamageMultiplier);
            }
        
        return damage;
    }

}
