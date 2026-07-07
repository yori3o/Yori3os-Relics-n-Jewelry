package com.yori3o.yo_relics.common.mixin;


import com.yori3o.yo_relics.common.init.ItemRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketsApi;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;



@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {

    @Shadow public abstract FluidState getFluidState();

    @ModifyReturnValue(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"))
    private VoxelShape addFluidCollision(VoxelShape originalShape, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {

        FluidState fluidState = this.getFluidState();

        if (!(collisionContext instanceof EntityCollisionContext entityCollisionContext)) return originalShape;

        if (!(entityCollisionContext.getEntity() instanceof Player player)) return originalShape;

        if (!fluidState.is(FluidTags.WATER)) return originalShape;

        if (!hasWaterBoots(player)) return originalShape;

        if (player.isCrouching() || player.isSprinting()) return originalShape;

        if (fluidState.isEmpty() || !blockGetter.getFluidState(blockPos.above()).isEmpty()) {
            return originalShape;
        }

        double stepHeight = player.getAttributeValue(Attributes.STEP_HEIGHT);
        VoxelShape fluidShape = Shapes.box(0.0, 0.0, 0.0, 1.0, fluidState.getHeight(blockGetter, blockPos), 1.0);

        if (collisionContext.isAbove(fluidShape.move(0, -stepHeight, 0), blockPos, false)) {
            return Shapes.or(fluidShape, originalShape);
        }
        
        return originalShape;
    }

    private boolean hasWaterBoots(Player player) {
        TrinketAttachment tc = TrinketsApi.getAttachment(player);
        return (tc.isEquipped(ItemRegistry.WATER_WALKING_BOOTS));
    }
}