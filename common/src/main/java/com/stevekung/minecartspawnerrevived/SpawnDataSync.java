package com.stevekung.minecartspawnerrevived;

import java.util.Optional;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.SpawnData;

/**
 * <p>Sends SpawnData of the Spawner Minecart from the server to the clients. Must be called from the server thread.</p>
 */
public class SpawnDataSync
{
    /**
     * Reply to a player who requested SpawnData.
     */
    public static void handleRequest(ServerPlayer player, int entityId)
    {
        if (player.level().getEntity(entityId) instanceof MinecartSpawner spawner && Platform.canSendToPlayer(player, SendSpawnDataPacket.TYPE))
        {
            createPacket(player.level(), spawner).ifPresent(player.connection::send);
        }
    }

    /**
     * Send current SpawnData to every player tracking the spawner. Players without this mod are skipped.
     */
    public static void sendToTrackingPlayers(MinecartSpawner spawner)
    {
        if (spawner.level() instanceof ServerLevel level)
        {
            createPacket(level, spawner).ifPresent(packet -> level.getChunkSource().sendToTrackingPlayersFiltered(spawner, packet, player -> Platform.canSendToPlayer(player, SendSpawnDataPacket.TYPE)));
        }
    }

    private static Optional<ClientboundCustomPayloadPacket> createPacket(ServerLevel level, MinecartSpawner spawner)
    {
        var spawnData = spawner.getSpawner().getOrCreateNextSpawnData(level, level.getRandom(), spawner.blockPosition());

        return SpawnData.CODEC.encodeStart(NbtOps.INSTANCE, spawnData).resultOrPartial(string -> MinecartSpawnerRevived.LOGGER.warn("Unable to encode SpawnData: {}", string)).map(tag ->
        {
            var compound = new CompoundTag();
            compound.put(BaseSpawner.SPAWN_DATA_TAG, tag);
            return new ClientboundCustomPayloadPacket(new SendSpawnDataPacket(spawner.getId(), compound));
        });
    }
}