package com.stevekung.minecartspawnerrevived.fabric;

import com.stevekung.minecartspawnerrevived.MinecartSpawnerRevived;
import com.stevekung.minecartspawnerrevived.RequestSpawnDataPacket;
import com.stevekung.minecartspawnerrevived.SendSpawnDataPacket;
import com.stevekung.minecartspawnerrevived.SpawnDataSync;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class MinecartSpawnerRevivedFabric
{
    public static void init()
    {
        MinecartSpawnerRevived.init();
        PayloadTypeRegistry.serverboundPlay().register(RequestSpawnDataPacket.TYPE, RequestSpawnDataPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SendSpawnDataPacket.TYPE, SendSpawnDataPacket.CODEC);

        // Make sure to run on the server thread because we use level.getRandom() to get SpawnData from the server side. This will prevent "Accessing LegacyRandomSource from multiple threads" error.
        ServerPlayNetworking.registerGlobalReceiver(RequestSpawnDataPacket.TYPE, (packet, context) -> context.server().execute(() -> SpawnDataSync.handleRequest(context.player(), packet.entityId())));
    }
}