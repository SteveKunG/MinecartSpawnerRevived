package com.stevekung.minecartspawnerrevived.client;

import com.stevekung.minecartspawnerrevived.MinecartSpawnerRevived;
import com.stevekung.minecartspawnerrevived.SendSpawnDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.SpawnData;

public class ClientPacket
{
    public static void setSpawnerDisplay(SendSpawnDataPacket packet)
    {
        var level = Minecraft.getInstance().level;

        if (level == null || packet.spawnDataTag() == null || !(level.getEntity(packet.entityId()) instanceof MinecartSpawner spawner))
        {
            return;
        }

        var entityToSpawn = packet.spawnDataTag().read(BaseSpawner.SPAWN_DATA_TAG, SpawnData.CODEC, NbtOps.INSTANCE).orElseGet(() ->
        {
            MinecartSpawnerRevived.LOGGER.warn("Received invalid SpawnData for entity {}", packet.entityId());
            return new SpawnData();
        }).entityToSpawn();

        // The spawner can be empty, in this case remove the previous display entity.
        spawner.getSpawner().displayEntity = entityToSpawn.getString("id").isEmpty() ? null : EntityType.loadEntityRecursive(entityToSpawn, level, new EntitySpawnRequest(EntitySpawnReason.SPAWNER, true), BaseSpawner.SET_DISPLAY_ENTITY_ID);
    }
}