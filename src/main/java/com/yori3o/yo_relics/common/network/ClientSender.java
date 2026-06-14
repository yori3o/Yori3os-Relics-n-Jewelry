package com.yori3o.yo_relics.common.network;


import net.minecraft.client.Minecraft;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;



public class ClientSender {

    public static void dash() {
            
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getConnection() == null) return;

        DashPayload payload = new DashPayload();

        ClientPlayNetworking.send(payload);
    }

    public static void rageUsed(int durationInTicks) {
            
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getConnection() == null) return;

        RageUsedPayload payload = new RageUsedPayload(
            durationInTicks
        );

        ClientPlayNetworking.send(payload);
    }

    public static void castSpell(String type) {
            
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getConnection() == null) return;

        CastSpellPayload payload = new CastSpellPayload(
            type
        );

        ClientPlayNetworking.send(payload);
    }
}
