package com.yori3o.yo_relics.common.server;


import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;



public class RageServerHandler {
    
    public static final Map<UUID, Integer> ragesLeft = new HashMap<>();

    
    public static final float SPEED_MODIFIER_IN_RAGE = 0.20f;
    public static final Identifier SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("yo_relics", "movement_speed_rage");

    public static final float DAMAGE_MODIFIER_IN_RAGE = 0.50f;
    public static final Identifier DAMAGE_MODIFIER_ID = Identifier.fromNamespaceAndPath("yo_relics", "attack_damage_rage");

    public static final float ARMOR_MODIFIER_IN_RAGE = 4f;
    public static final Identifier ARMOR_MODIFIER_ID = Identifier.fromNamespaceAndPath("yo_relics", "resistance_rage");
    

    
    public static void activeRageForPlayer(Player player) {
        player.getAttribute(Attributes.MOVEMENT_SPEED).addTransientModifier(
            new AttributeModifier(SPEED_MODIFIER_ID, SPEED_MODIFIER_IN_RAGE, Operation.ADD_MULTIPLIED_TOTAL)
        );
        player.getAttribute(Attributes.ATTACK_DAMAGE).addTransientModifier(
            new AttributeModifier(DAMAGE_MODIFIER_ID, DAMAGE_MODIFIER_IN_RAGE, Operation.ADD_MULTIPLIED_TOTAL)
        );
        player.getAttribute(Attributes.ARMOR).addTransientModifier(
            new AttributeModifier(ARMOR_MODIFIER_ID, ARMOR_MODIFIER_IN_RAGE, Operation.ADD_VALUE)
        );
    }

    public static void stopRageForPlayer(Player player) {
        player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED_MODIFIER_ID);
        player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(DAMAGE_MODIFIER_ID);
        player.getAttribute(Attributes.ARMOR).removeModifier(ARMOR_MODIFIER_ID);
    }

}