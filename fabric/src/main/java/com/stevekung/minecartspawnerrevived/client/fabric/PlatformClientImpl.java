package com.stevekung.minecartspawnerrevived.client.fabric;

import com.stevekung.minecartspawnerrevived.RequestSpawnDataPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class PlatformClientImpl
{
    public static void sendSpawnDataRequest(int entityId)
    {
        if (ClientPlayNetworking.canSend(RequestSpawnDataPacket.TYPE))
        {
            ClientPlayNetworking.send(new RequestSpawnDataPacket(entityId));
        }
    }
}