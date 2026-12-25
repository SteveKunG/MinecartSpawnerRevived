package com.stevekung.minecartspawnerrevived.fabric;

import com.stevekung.minecartspawnerrevived.SendSpawnDataPacket;
import com.stevekung.minecartspawnerrevived.client.ClientPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class MinecartSpawnerRevivedClientFabric
{
    public static void init()
    {
        ClientPlayNetworking.registerGlobalReceiver(SendSpawnDataPacket.TYPE, (packet, _) -> ClientPacket.setSpawnerDisplay(packet));
    }
}