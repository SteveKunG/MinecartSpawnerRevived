package com.stevekung.minecartspawnerrevived.fabric;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;

public class PlatformImpl
{
    public static void sendPacketOnInteract(MinecartSpawner entity)
    {
        if (entity.level() instanceof ServerLevel serverLevel)
        {
            for (var serverPlayer : PlayerLookup.tracking(entity))
            {
                MinecartSpawnerRevivedFabric.sendSpawnDataPacket(serverPlayer, entity.getId(), entity.getSpawner().getOrCreateNextSpawnData(serverLevel, serverLevel.getRandom(), entity.blockPosition()));
            }
        }
    }
}