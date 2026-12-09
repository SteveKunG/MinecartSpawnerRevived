package com.stevekung.minecartspawnerrevived.client.neoforge;

import com.stevekung.minecartspawnerrevived.RequestSpawnDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

public class PlatformClientImpl
{
    public static void sendSpawnDataRequestOnLoad(int entityId)
    {
        var connection = Minecraft.getInstance().getConnection();

        if (connection == null)
        {
            return;
        }

        connection.send(new ServerboundCustomPayloadPacket(new RequestSpawnDataPacket(entityId)));
    }
}