package com.stevekung.minecartspawnerrevived.client.neoforge;

import com.stevekung.minecartspawnerrevived.RequestSpawnDataPacket;
import net.minecraft.client.Minecraft;

public class PlatformClientImpl
{
    public static void sendSpawnDataRequest(int entityId)
    {
        var connection = Minecraft.getInstance().getConnection();

        // NeoForge throws an exception when sending a payload to the server that doesn't know about it.
        if (connection != null && connection.hasChannel(RequestSpawnDataPacket.TYPE))
        {
            connection.send(new RequestSpawnDataPacket(entityId));
        }
    }
}